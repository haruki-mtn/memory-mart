package jp.ac.memorymart.domain

import jp.ac.memorymart.data.model.MarketPost

internal data class RelatedMarketPosts(
    val bySeller: List<MarketPost>,
    val byCategory: List<MarketPost>,
)

internal fun relatedMarketPosts(post: MarketPost, posts: List<MarketPost>): RelatedMarketPosts {
    val otherPosts = posts.filterNot { it.id == post.id }.sortedByDescending { it.postedAtMillis }
    val bySeller = otherPosts.filter { it.seller.id == post.seller.id }.take(6)
    val shownIds = bySeller.mapTo(mutableSetOf()) { it.id }
    val byCategory = otherPosts.filter {
        it.memory.category == post.memory.category && it.id !in shownIds
    }.take(8)
    return RelatedMarketPosts(bySeller, byCategory)
}
