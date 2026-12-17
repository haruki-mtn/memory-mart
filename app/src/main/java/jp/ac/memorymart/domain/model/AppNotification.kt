package jp.ac.memorymart.domain.model

import androidx.annotation.StringRes

internal enum class NotificationKind { LIKE, COMMENT, OFFICIAL }

internal enum class NotificationScope(val kinds: Set<NotificationKind>) {
    FOR_ME(setOf(NotificationKind.LIKE, NotificationKind.COMMENT)),
    OFFICIAL(setOf(NotificationKind.OFFICIAL)),
}

internal data class AppNotification(
    val id: String,
    val kind: NotificationKind,
    val actor: Seller,
    val postedAtMillis: Long,
    val postId: String? = null,
    val postTitleSnapshot: String = "",
    val title: String = "",
    val body: String = "",
    val isRead: Boolean = true,
    @get:StringRes val titleWithBrand: Int? = null,
)
