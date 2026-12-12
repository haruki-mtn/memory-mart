package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryPostRepository internal constructor(initialFeed: PostFeed = PostFeed(emptyList())) : PostRepository {
    override val currentSeller get() = state.value.me

    private val state = MutableStateFlow(initialFeed)
    override val feed = state.asStateFlow()
    internal val comments: CommentRepository = InMemoryCommentRepository(state)

    internal fun updateCurrentSeller(seller: Seller) {
        state.update { current ->
            if (current.me == seller) return@update current
            current.copy(
                me = seller,
                posts = current.posts.map { it.withCurrentSeller(seller) },
                commentsByPost = current.commentsByPost.mapValues { (_, comments) ->
                    comments.map { if (it.author.id == seller.id) it.copy(author = seller) else it }
                },
            )
        }
    }

    override fun getPost(id: String): MarketPost? = state.value.posts.firstOrNull { it.id == id }

    override fun toggleLike(postId: String) {
        state.update { current ->
            if (current.posts.none { it.id == postId }) return@update current
            val wasLiked = postId in current.likedIds
            current.copy(
                posts = current.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(likeCount = post.likeCount + if (wasLiked) -1 else 1)
                    } else {
                        post
                    }
                },
                likedIds = if (wasLiked) current.likedIds - postId else current.likedIds + postId,
            )
        }
    }

    override suspend fun refresh() = Unit

    private fun MarketPost.withCurrentSeller(seller: Seller): MarketPost =
        if (this.seller.id == seller.id) {
            copy(seller = seller, memory = memory.copy(recorderProfile = seller.displayName))
        } else {
            this
        }
}
