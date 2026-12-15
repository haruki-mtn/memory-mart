package jp.ac.memorymart.domain.search

import jp.ac.memorymart.domain.model.MarketPost
internal enum class SearchSort { NEWEST, MOST_LIKED, OLDEST_MEMORY }

internal class PostSearchEngine {
    fun matchingPosts(posts: List<MarketPost>, query: String): List<MarketPost> {
        val normalized = SearchQueryNormalizer.normalize(query)
        if (normalized.isEmpty()) return posts
        val terms = normalized.split(' ')
        return posts.filter { post ->
            val fields = searchFields(post).map(SearchQueryNormalizer::normalize)
            terms.all { term -> fields.any { term in it } }
        }
    }

    fun sort(posts: List<MarketPost>, order: SearchSort): List<MarketPost> = when (order) {
        SearchSort.NEWEST -> posts.sortedWith(newest)
        SearchSort.MOST_LIKED -> posts.sortedWith(
            compareByDescending<MarketPost> { it.likeCount }.then(newest),
        )
        SearchSort.OLDEST_MEMORY -> posts.sortedWith(
            compareBy<MarketPost> { it.isSoldOut }.thenBy {
                if (it.remote == null) recordedMonth(it.memory.recordedAt)
                else it.remote.recordedYear?.times(12) ?: Int.MAX_VALUE
            }
                .then(newest),
        )
    }

    fun titleSuggestions(posts: List<MarketPost>, query: String): List<String> =
        suggestions(posts.asSequence().map { it.memory.title }, query)

    private fun suggestions(candidates: Sequence<String>, query: String): List<String> {
        val term = SearchQueryNormalizer.normalize(query)
        if (term.isEmpty()) return emptyList()
        return candidates
            .map { it to SearchQueryNormalizer.normalize(it) }
            .filter { (_, normalized) -> term in normalized }
            .distinctBy { it.second }
            .sortedWith(
                compareByDescending<Pair<String, String>> { it.second.startsWith(term) }
                    .thenBy { it.second.length },
            )
            .take(8)
            .map { it.first }
            .toList()
    }

    private fun searchFields(post: MarketPost): Sequence<String> = sequence {
        val memory = post.memory
        yield(memory.title)
        if (!post.isSoldOut) {
            yield(memory.summary)
            yield(post.remote?.emotionContext ?: memory.containsNote)
        }
    }

    private companion object {
        val newest = compareByDescending<MarketPost> { it.postedAtMillis }
        val yearMonth = Regex("""(\d{4})年\s*(\d{1,2})月""")

        fun recordedMonth(recordedAt: String): Int {
            val match = yearMonth.matchEntire(SearchQueryNormalizer.normalize(recordedAt))
                ?: return Int.MAX_VALUE
            val year = match.groupValues[1].toInt()
            val month = match.groupValues[2].toInt()
            return if (month in 1..12) year * 12 + month else Int.MAX_VALUE
        }
    }
}
