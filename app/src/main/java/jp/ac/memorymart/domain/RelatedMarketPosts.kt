package jp.ac.memorymart.domain

import jp.ac.memorymart.domain.model.MarketPost

internal data class RelatedMarketPosts(
    val bySeller: List<MarketPost>,
)

internal fun relatedMarketPosts(post: MarketPost, posts: List<MarketPost>): RelatedMarketPosts {
    val otherPosts = posts.filterNot { it.id == post.id }.sortedByDescending { it.postedAtMillis }
    val bySeller = if (post.remote != null) emptyList()
        else otherPosts.filter { it.remote == null && it.seller.id == post.seller.id }.take(6)
    return RelatedMarketPosts(bySeller)
}
