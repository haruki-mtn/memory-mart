package jp.ac.memorymart.domain.model

data class Comment(
    val id: String,
    val postId: String,
    val author: Seller,
    val text: String,
    val postedAtMillis: Long,
)
