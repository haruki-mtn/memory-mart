package jp.ac.memorymart.domain.format

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import jp.ac.memorymart.domain.model.AppNotification
import jp.ac.memorymart.domain.model.NotificationKind

internal object NotificationFormatter {
    private val dateFormat = DateTimeFormatter.ofPattern("uuuu.MM.dd", Locale.ROOT)

    fun headline(notice: AppNotification, like: String, comment: String): String = when (notice.kind) {
        NotificationKind.LIKE -> format(like, notice)
        NotificationKind.COMMENT -> format(comment, notice)
        NotificationKind.OFFICIAL -> notice.title
    }

    private fun format(template: String, notice: AppNotification): String =
        String.format(template, notice.actor.displayName, notice.postTitleSnapshot)

    fun date(postedAtMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(postedAtMillis).atZone(zone).format(dateFormat)
}
