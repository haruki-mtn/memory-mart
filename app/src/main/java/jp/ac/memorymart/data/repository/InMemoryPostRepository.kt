package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.sample.SampleComments
import jp.ac.memorymart.data.sample.SamplePosts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryPostRepository(
    memoryRepository: MemoryRepository = SampleMemoryRepository,
    nowMillis: Long = System.currentTimeMillis(),
    seedMyPosts: Boolean = false,
    showSamples: Boolean = true,
) : PostRepository {
    override val currentSeller get() = state.value.me

    private val state = MutableStateFlow(
        if (showSamples) createFeed(memoryRepository, nowMillis, seedMyPosts) else PostFeed(emptyList()),
    )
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

    private fun createFeed(memoryRepository: MemoryRepository, nowMillis: Long, seedMyPosts: Boolean): PostFeed {
        val posts = SamplePosts.create(memoryRepository, nowMillis).sortedByDescending { it.postedAtMillis }
        val demos = if (seedMyPosts) SamplePosts.createMine(nowMillis) else emptyList()
        val demoPosts = demos.map { it.first }
        val comments = SampleComments.create(posts, nowMillis) + SampleComments.createForMine(demoPosts, nowMillis)
        return PostFeed(
            posts = (posts + demoPosts).sortedByDescending { it.postedAtMillis }
                .map { it.copy(commentCount = comments[it.id].orEmpty().size) },
            commentsByPost = comments,
            recordsByPost = demos.associate { (post, record) -> post.id to record },
        )
    }

    private fun MarketPost.withCurrentSeller(seller: Seller): MarketPost =
        if (this.seller.id == seller.id) {
            copy(seller = seller, memory = memory.copy(recorderProfile = seller.displayName))
        } else {
            this
        }
}
