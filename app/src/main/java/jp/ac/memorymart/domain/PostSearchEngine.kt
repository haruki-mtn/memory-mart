package jp.ac.memorymart.domain

import jp.ac.memorymart.data.model.MarketPost
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.shelf

internal enum class SellerKind { ALL, OFFICIAL, USERS }

internal enum class SearchSort { NEWEST, MOST_LIKED, OLDEST_MEMORY }

internal data class SearchFilter(
    val categories: Set<MemoryCategory> = emptySet(),
    val excludeSoldOut: Boolean = false,
    val sellerKind: SellerKind = SellerKind.ALL,
) {
    val conditionCount: Int
        get() = categories.size + (if (excludeSoldOut) 1 else 0) +
            (if (sellerKind != SellerKind.ALL) 1 else 0)

    fun matches(post: MarketPost): Boolean {
        if (post.isSoldOut && (excludeSoldOut || categories.isNotEmpty())) return false
        if (categories.isNotEmpty() && post.shelf !in categories) return false
        return when (sellerKind) {
            SellerKind.ALL -> true
            SellerKind.OFFICIAL -> post.seller.isOfficial
            SellerKind.USERS -> !post.seller.isOfficial
        }
    }
}

internal class PostSearchEngine(
    private val categoryNames: Map<MemoryCategory, String>,
    private val companions: (MarketPost) -> List<String>,
) {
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

    fun suggestions(posts: List<MarketPost>, query: String): List<String> =
        suggestions(posts.asSequence().flatMap(::suggestionFields) + categoryNames.values.asSequence(), query)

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

    fun keywords(posts: List<MarketPost>): List<String> = posts.asSequence()
        .filterNot { it.isSoldOut }
        .flatMap { it.memory.ingredients.asSequence() }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(12)
        .map { it.key }

    private fun searchFields(post: MarketPost): Sequence<String> = sequence {
        val memory = post.memory
        yieldAll(suggestionFields(post))
        if (!post.isSoldOut) {
            yield(memory.summary)
            yield(memory.background)
            yieldAll(companions(post))
            memory.delivery?.to?.let { yield(it) }
            memory.letterBody?.let { yield(it) }
            yield(categoryNames.getValue(memory.category))
        }
    }

    private fun suggestionFields(post: MarketPost): Sequence<String> = sequence {
        val memory = post.memory
        yield(memory.title)
        if (!post.isSoldOut) {
            yieldAll(memory.ingredients)
            yield(memory.containsNote)
            yield(memory.place)
            yield(post.seller.displayName)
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
