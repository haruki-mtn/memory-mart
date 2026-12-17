package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.model.Comment
import kotlinx.coroutines.flow.Flow

interface CommentRepository {
    fun observeComments(postId: String): Flow<List<Comment>>
    fun addComment(postId: String, text: String): Comment?
    fun deleteComment(commentId: String)
}
