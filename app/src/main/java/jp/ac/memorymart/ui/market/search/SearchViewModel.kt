package jp.ac.memorymart.ui.market.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ac.memorymart.data.model.MarketPost
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.SearchHistoryRepository
import jp.ac.memorymart.domain.PostSearchEngine
import jp.ac.memorymart.domain.SearchFilter
import jp.ac.memorymart.domain.SearchQueryNormalizer
import jp.ac.memorymart.domain.SearchSort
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
    val keywords: List<String> = emptyList(),
    val matches: List<MarketPost> = emptyList(),
) {
    fun countFor(filter: SearchFilter): Int = matches.count(filter::matches)
}

internal class SearchViewModel(
    private val posts: PostRepository,
    private val history: SearchHistoryRepository,
    private val engine: PostSearchEngine,
) : ViewModel() {
    private var currentPosts = posts.feed.value.posts
    private val state = MutableStateFlow(
        SearchUiState(
            history = history.history.value,
            likedIds = posts.feed.value.likedIds,
            keywords = engine.keywords(currentPosts),
        ),
    )
    val uiState = state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(posts.observePosts(), posts.observeLikedIds(), history.history, ::Triple)
                .collect { (updatedPosts, likedIds, queries) ->
                    currentPosts = updatedPosts
                    state.update {
                        derive(it.copy(history = queries, likedIds = likedIds, keywords = engine.keywords(updatedPosts)))
                    }
                }
        }
    }

    fun editQuery(query: String) {
        if (query.isEmpty()) {
            returnToLanding()
        } else {
            state.update { derive(it.copy(query = query, mode = SearchMode.SUGGEST)) }
        }
    }

    fun focusQuery() {
        state.update {
            if (it.query.isEmpty()) it else derive(it.copy(mode = SearchMode.SUGGEST))
        }
    }

    fun submit(query: String): Boolean {
        if (SearchQueryNormalizer.normalize(query).isEmpty()) return false
        history.add(query)
        state.update { derive(it.copy(query = query.trim(), mode = SearchMode.RESULTS)) }
        return true
    }

    fun selectCategory(category: MemoryCategory) {
        state.update {
            derive(it.copy(query = "", mode = SearchMode.RESULTS, filter = SearchFilter(setOf(category))))
        }
    }

    fun applyFilter(filter: SearchFilter) {
        state.update { derive(it.copy(filter = filter)) }
    }

    fun setSort(sort: SearchSort) {
        state.update { derive(it.copy(sort = sort)) }
    }

    fun returnToLanding() {
        state.update {
            derive(it.copy(query = "", mode = SearchMode.LANDING, filter = SearchFilter(), sort = SearchSort.NEWEST))
        }
    }

    fun dismissSuggestions(): Boolean {
        if (state.value.mode != SearchMode.SUGGEST) return false
        returnToLanding()
        return true
    }

    fun requestFocus() {
        state.update { it.copy(focusRequest = true) }
    }

    fun consumeFocusRequest() {
        state.update { it.copy(focusRequest = false) }
    }

    fun removeHistory(query: String) = history.remove(query)
    fun clearHistory() = history.clear()
    fun toggleLike(id: String) = posts.toggleLike(id)

    private fun derive(state: SearchUiState): SearchUiState = when (state.mode) {
        SearchMode.LANDING -> state.copy(suggestions = emptyList(), results = emptyList(), matches = emptyList())
        SearchMode.SUGGEST -> state.copy(
            suggestions = engine.suggestions(currentPosts, state.query),
            results = emptyList(),
            matches = emptyList(),
        )
        SearchMode.RESULTS -> {
            val matches = engine.matchingPosts(currentPosts, state.query)
            state.copy(
                suggestions = emptyList(),
                matches = matches,
                results = engine.sort(matches.filter(state.filter::matches), state.sort),
            )
        }
    }
}
