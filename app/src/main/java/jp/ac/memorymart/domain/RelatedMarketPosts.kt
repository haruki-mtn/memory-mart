package jp.ac.memorymart.domain

import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.shelf

internal data class RelatedMarketPosts(
    val bySeller: List<MarketPost>,
    val byCategory: List<MarketPost>,
)

internal fun relatedMarketPosts(post: MarketPost, posts: List<MarketPost>): RelatedMarketPosts {
    val otherPosts = posts.filterNot { it.id == post.id }.sortedByDescending { it.postedAtMillis }
    val bySeller = if (post.remote != null) emptyList()
        else otherPosts.filter { it.remote == null && it.seller.id == post.seller.id }.take(6)
    val shownIds = bySeller.mapTo(mutableSetOf()) { it.id }
    val byCategory = otherPosts.filter {
        it.shelf != null && it.shelf == post.shelf && it.id !in shownIds
    }.take(8)
    return RelatedMarketPosts(bySeller, byCategory)
}
