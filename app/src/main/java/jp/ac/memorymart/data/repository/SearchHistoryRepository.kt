package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.search.SearchQueryNormalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal interface SearchHistoryRepository {
    val history: StateFlow<List<String>>
    fun add(query: String)
    fun remove(query: String)
    fun clear()
}

internal class InMemorySearchHistoryRepository(seedSamples: Boolean = true) : SearchHistoryRepository {
    private val entries = MutableStateFlow(if (seedSamples) listOf("花火", "手紙") else emptyList())
    override val history = entries.asStateFlow()

    override fun add(query: String) {
        val key = SearchQueryNormalizer.normalize(query)
        if (key.isEmpty()) return
        entries.update { current ->
            (listOf(query.trim()) + current.filterNot { SearchQueryNormalizer.normalize(it) == key })
                .take(MAX_ENTRIES)
        }
    }

    override fun remove(query: String) {
        val key = SearchQueryNormalizer.normalize(query)
        entries.update { current -> current.filterNot { SearchQueryNormalizer.normalize(it) == key } }
    }

    override fun clear() {
        entries.value = emptyList()
    }

    private companion object {
        const val MAX_ENTRIES = 10
    }
}
