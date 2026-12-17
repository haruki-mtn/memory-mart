package jp.ac.memorymart.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ac.memorymart.ui.components.TagLoader
import jp.ac.memorymart.domain.model.TagFilter
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.data.repository.CloudPosts
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.data.repository.PostReadException
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.SearchHistoryRepository
import jp.ac.memorymart.domain.search.PostSearchEngine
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
    val filter: TagFilter = TagFilter(),
    val mode: SearchMode = SearchMode.LANDING,
    val sort: SearchSort = SearchSort.NEWEST,
    val history: List<String> = emptyList(),
    val results: List<MarketPost> = emptyList(),
    val focusRequest: Boolean = false,
    val likedIds: Set<String> = emptySet(),
    val suggestions: List<String> = emptyList(),
    val status: PostLoadStatus = PostLoadStatus.Ready,
)

internal class SearchViewModel(
    private val posts: PostRepository,
    private val history: SearchHistoryRepository,
    private val engine: PostSearchEngine,
) : ViewModel() {
    private val cloud = posts as? CloudPosts
    val tagLoader = TagLoader(cloud, viewModelScope)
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
                    accountChanged -> {
                        returnToLanding()
                        tagLoader.load()
                    }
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
        if (query.isEmpty() && !state.value.filter.isEmpty) submit("")
        else if (query.isEmpty()) returnToLanding()
        else changeMode(SearchMode.SUGGEST, query)
    }

    fun focusQuery() {
        val query = state.value.query
        if (query.isNotEmpty()) changeMode(SearchMode.SUGGEST, query)
    }

    fun toggleContent(id: String) = changeFilter { copy(contents = contents.toggle(id)) }
    fun toggleEmotion(id: String) = changeFilter { copy(emotions = emotions.toggle(id)) }

    private fun Set<String>.toggle(id: String) = if (id in this) this - id else this + id

    private fun changeFilter(change: TagFilter.() -> TagFilter) {
        state.update { it.copy(filter = it.filter.change()) }
        if (!submit(state.value.query)) returnToLanding()
    }

    fun submit(query: String): Boolean {
        val blank = SearchQueryNormalizer.normalize(query).isEmpty()
        if (blank && state.value.filter.isEmpty) return false
        if (!blank) history.add(query)
        state.update { it.copy(query = query.trim(), mode = SearchMode.RESULTS) }
        runSearch()
        return true
    }

    fun setSort(sort: SearchSort) {
        state.update { derive(it.copy(sort = sort)) }
    }

    fun retry() {
        if (state.value.mode != SearchMode.RESULTS) viewModelScope.launch { posts.refresh() }
        else runSearch()
    }

    fun returnToLanding() {
        state.update { it.copy(sort = SearchSort.NEWEST, filter = TagFilter()) }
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
        if (cloud == null || request.mode != SearchMode.RESULTS) {
            state.update(::derive)
            return
        }
        state.update { derive(it.copy(status = PostLoadStatus.Loading)) }
        val revision = feed.sessionRevision
        searchJob = viewModelScope.launch {
            try {
                val hits = cloud.search(request.query, request.filter)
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
            return base.copy(suggestions = emptyList(), results = emptyList(), status = feed.status)
        }
        if (base.mode == SearchMode.SUGGEST) {
            return base.copy(
                suggestions = engine.titleSuggestions((feed.posts + feed.searchedPosts.values).distinctBy { it.id }, base.query),
                results = emptyList(),
                status = feed.status,
            )
        }
        val remoteSearch = cloud != null
        val matches = if (remoteSearch) remoteIds.mapNotNull(feed.searchedPosts::get)
            else engine.matchingPosts(feed.posts, base.query)
        return base.copy(
            suggestions = emptyList(),
            results = engine.sort(matches, base.sort),
            status = if (remoteSearch) base.status else feed.status,
        )
    }
}
