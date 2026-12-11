package jp.ac.memorymart.data.model

data class Seller(
    val id: String,
    val displayName: String,
    val bio: String,
    val isOfficial: Boolean = false,
    val isMe: Boolean = false,
)

data class MarketPost(
    val id: String,
    val seller: Seller,
    val memory: Memory,
    val likeCount: Int,
    val commentCount: Int,
    val postedAtMillis: Long,
    val isSoldOut: Boolean = false,
    val coverImageName: String? = null,
    val thumbnail: MemoryPhoto? = null,
)
