package jp.ac.memorymart.domain.model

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
    val remote: RemotePostInfo? = null,
)

/** 閲覧 API から受け取る項目。期限つきの URL はここに保持しない。 */
data class RemotePostInfo(
    val shelf: MemoryCategory?,
    val categoryName: String?,
    val recordedYear: Int?,
    val emotionContext: String,
    val hasPhoto: Boolean,
    val hasAudio: Boolean,
    val sessionRevision: Long,
    val isMine: Boolean = false,
    val isPrivate: Boolean = false,
)

val MarketPost.shelf: MemoryCategory?
    get() = if (remote == null) memory.category else remote.shelf
