package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.model.UserMemory
import jp.ac.memorymart.domain.model.Comment
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.auth.currentUserSeller
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

data class PostFeed(
    val posts: List<MarketPost>,
    val likedIds: Set<String> = emptySet(),
    internal val commentsByPost: Map<String, List<Comment>> = emptyMap(),
    internal val recordsByPost: Map<String, UserMemory> = emptyMap(),
    internal val me: Seller = currentUserSeller(),
    val status: PostLoadStatus = PostLoadStatus.Ready,
    val refreshError: PostLoadStatus? = null,
    val sessionRevision: Long = 0,
    internal val searchedPosts: Map<String, MarketPost> = emptyMap(),
    internal val mutationVersion: Long = 0,
)

enum class PostLoadStatus { Loading, Ready, Failed, Unauthorized, Unconfigured }
enum class DeleteResult { Deleted, LinkedToProduct, Failed }

interface PostRepository {
    val currentSeller: Seller
    val feed: StateFlow<PostFeed>

    fun observePosts(): Flow<List<MarketPost>> = feed.map { it.posts }
    fun getPost(id: String): MarketPost?
    fun getRecord(id: String): UserMemory? = feed.value.recordsByPost[id]
    suspend fun deletePost(id: String): DeleteResult = DeleteResult.Failed
    fun getSeller(id: String): Seller? =
        currentSeller.takeIf { it.id == id } ?: feed.value.posts.firstNotNullOfOrNull { post ->
            post.seller.takeIf { it.id == id }
        }
    fun observeLikedIds(): Flow<Set<String>> = feed.map { it.likedIds }
    fun toggleLike(postId: String)
    suspend fun refresh()
}
