package jp.ac.memorymart.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.data.repository.CloudPosts
import jp.ac.memorymart.data.repository.PostFeed
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.data.repository.PostReadException
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.SearchHistoryRepository
import jp.ac.memorymart.domain.search.PostSearchEngine
import jp.ac.memorymart.domain.search.SearchFilter
import jp.ac.memorymart.domain.search.SearchQueryNormalizer
import jp.ac.memorymart.domain.search.SearchSort
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class SearchMode { LANDING, SUGGEST, RESULTS }

internal data class SearchUiState(
    val query: String = "",
    val mode: SearchMode = SearchMode.LANDING,
    val filter: SearchFilter = SearchFilter(),
    val sort: SearchSort = SearchSort.NEWEST,
    val history: List<String> = emptyList(),
    val results: List<MarketPost> = emptyList(),
    val focusRequest: Boolean = false,
    val likedIds: Set<String> = emptySet(),
    val suggestions: List<String> = emptyList(),
    val matches: List<MarketPost> = emptyList(),
    val status: PostLoadStatus = PostLoadStatus.Ready,
) {
    fun countFor(filter: SearchFilter): Int = matches.count(filter::matches)
}

internal class SearchViewModel(
    private val posts: PostRepository,
    private val history: SearchHistoryRepository,
    private val engine: PostSearchEngine,
) : ViewModel() {
    private val cloud = posts as? CloudPosts
    private var feed = posts.feed.value
    private var searchJob: Job? = null
    private var remoteIds = emptyList<String>()
    private val state = MutableStateFlow(SearchUiState(history = history.history.value, status = feed.status))
    val uiState = state.asStateFlow()

    init {
        cloud?.start()
        viewModelScope.launch {
            combine(posts.feed, history.history, ::Pair).collect { (updated, queries) ->
                val accountChanged = updated.sessionRevision != feed.sessionRevision
                val postsChanged = updated.mutationVersion != feed.mutationVersion
                feed = updated
                state.update { it.copy(history = queries) }
                when {
                    accountChanged -> returnToLanding()
                    postsChanged -> {
                        state.update(::derive)
                        runSearch(keepResults = true)
                    }
                    else -> state.update(::derive)
                }
            }
        }
    }

    fun editQuery(query: String) {
        if (query.isEmpty()) returnToLanding()
        else changeMode(SearchMode.SUGGEST, query)
    }

    fun focusQuery() {
        val query = state.value.query
        if (query.isNotEmpty()) changeMode(SearchMode.SUGGEST, query)
    }

    fun submit(query: String): Boolean {
        if (SearchQueryNormalizer.normalize(query).isEmpty()) return false
        history.add(query)
        state.update { it.copy(query = query.trim(), mode = SearchMode.RESULTS) }
        runSearch()
        return true
    }

    fun selectCategory(category: MemoryCategory) {
        state.update { it.copy(query = "", mode = SearchMode.RESULTS, filter = SearchFilter(setOf(category))) }
        runSearch()
    }

    fun applyFilter(filter: SearchFilter) {
        if (filter == state.value.filter) return
        state.update { it.copy(filter = filter) }
        runSearch()
    }

    fun setSort(sort: SearchSort) {
        state.update { derive(it.copy(sort = sort)) }
    }

    fun retry() {
        if (state.value.query.isBlank()) viewModelScope.launch { posts.refresh() }
        else runSearch()
    }

    fun returnToLanding() {
        state.update { it.copy(filter = SearchFilter(), sort = SearchSort.NEWEST) }
        changeMode(SearchMode.LANDING, "")
    }

    fun dismissSuggestions(): Boolean {
        if (state.value.mode != SearchMode.SUGGEST) return false
        returnToLanding()
        return true
    }

    fun requestFocus() { state.update { it.copy(focusRequest = true) } }
    fun consumeFocusRequest() { state.update { it.copy(focusRequest = false) } }
    fun removeHistory(query: String) = history.remove(query)
    fun clearHistory() = history.clear()
    fun toggleLike(id: String) = posts.toggleLike(id)

    private fun changeMode(mode: SearchMode, query: String) {
        searchJob?.cancel()
        remoteIds = emptyList()
        state.update { derive(it.copy(mode = mode, query = query)) }
    }

    private fun runSearch(keepResults: Boolean = false) {
        searchJob?.cancel()
        if (!keepResults) remoteIds = emptyList()
        val request = state.value
        if (cloud == null || request.mode != SearchMode.RESULTS || request.query.isBlank()) {
            state.update(::derive)
            return
        }
        state.update { derive(it.copy(status = PostLoadStatus.Loading)) }
        val revision = feed.sessionRevision
        searchJob = viewModelScope.launch {
            try {
                val hits = cloud.search(request.query, request.filter.categories.singleOrNull())
                if (posts.feed.value.sessionRevision != revision) return@launch
                feed = posts.feed.value
                remoteIds = hits.map { it.id }
                state.update { derive(it.copy(status = PostLoadStatus.Ready)) }
            } catch (error: PostReadException) {
                if (posts.feed.value.sessionRevision == revision) {
                    state.update { derive(it.copy(status = error.status)) }
                }
            }
        }
    }

    private fun derive(current: SearchUiState): SearchUiState {
        val base = current.copy(likedIds = feed.likedIds)
        if (base.mode == SearchMode.LANDING) {
            return base.copy(suggestions = emptyList(), results = emptyList(), matches = emptyList(), status = feed.status)
        }
        if (base.mode == SearchMode.SUGGEST) {
            return base.copy(
                suggestions = engine.titleSuggestions((feed.posts + feed.searchedPosts.values).distinctBy { it.id }, base.query),
                results = emptyList(),
                matches = emptyList(),
                status = feed.status,
            )
        }
        val byKeyword = cloud != null && base.query.isNotBlank()
        val (local, remote) = if (byKeyword) {
            engine.matchingPosts(feed.posts.filter { it.remote == null }, base.query) to
                remoteIds.mapNotNull(feed.searchedPosts::get)
        } else {
            engine.matchingPosts(feed.posts, base.query).partition { it.remote == null }
        }
        val filteredLocal = local.filter(base.filter::matches)
        val filteredRemote = remote.filter(base.filter::matches)
        val results = if (base.sort == SearchSort.NEWEST) {
            engine.sort(filteredLocal, base.sort) + engine.sort(filteredRemote, base.sort)
        } else engine.sort(filteredLocal + filteredRemote, base.sort)
        return base.copy(
            suggestions = emptyList(),
            matches = local + remote,
            results = results,
            status = if (byKeyword) base.status else feed.status,
        )
    }
}
