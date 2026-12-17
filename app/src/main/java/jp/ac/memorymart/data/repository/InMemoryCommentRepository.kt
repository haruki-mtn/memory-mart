package jp.ac.memorymart.data.repository

import java.util.UUID
import jp.ac.memorymart.domain.model.Comment
import jp.ac.memorymart.domain.format.CommentText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class InMemoryCommentRepository(
    private val state: MutableStateFlow<PostFeed>,
) : CommentRepository {
    override fun observeComments(postId: String) =
        state.map { it.commentsByPost[postId].orEmpty() }.distinctUntilChanged()

    override fun addComment(postId: String, text: String): Comment? {
        val body = CommentText.forSubmission(text) ?: return null
        val id = UUID.randomUUID().toString()
        while (true) {
            val current = state.value
            val post = current.posts.firstOrNull { it.id == postId && !it.isSoldOut } ?: return null
            val comments = current.commentsByPost[postId].orEmpty()
            val latestTime = comments.lastOrNull()?.postedAtMillis ?: post.postedAtMillis
            val comment = Comment(id, postId, current.me, body, maxOf(System.currentTimeMillis(), latestTime))
            if (state.compareAndSet(current, current.withComments(postId, comments + comment))) return comment
        }
    }

    override fun deleteComment(commentId: String) {
        state.update { current ->
            val entry = current.commentsByPost.entries.firstOrNull { (_, comments) ->
                comments.any { it.id == commentId && it.author.id == current.me.id }
            } ?: return@update current
            current.withComments(entry.key, entry.value.filterNot { it.id == commentId })
        }
    }

    private fun PostFeed.withComments(postId: String, comments: List<Comment>): PostFeed = copy(
        posts = posts.map { if (it.id == postId) it.copy(commentCount = comments.size) else it },
        commentsByPost = commentsByPost + (postId to comments),
    )
}
