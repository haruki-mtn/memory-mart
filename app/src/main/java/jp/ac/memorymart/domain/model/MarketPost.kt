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
    val userId: String?,
    val price: Int,
    val recordedYear: Int?,
    val hasPhoto: Boolean,
    val hasAudio: Boolean,
    val sessionRevision: Long,
    val isMine: Boolean = false,
    val isPrivate: Boolean = false,
    val productId: String? = null,
    val contentId: String? = null,
    val emotionId: String? = null,
    val contentName: String? = null,
    val emotionName: String? = null,
)

internal data class TagOption(val id: String, val name: String)
internal data class TagOptions(val contents: List<TagOption>, val emotions: List<TagOption>)
internal data class TagFilter(
    val contents: Set<String> = emptySet(),
    val emotions: Set<String> = emptySet(),
) {
    val isEmpty get() = contents.isEmpty() && emotions.isEmpty()
}

val MarketPost.tagLabel get() = memory.tags.joinToString(" · ")
val MarketPost.price: Int get() = remote?.price ?: 0
