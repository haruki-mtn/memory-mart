package jp.ac.memorymart.domain.format

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class TimeAgoUnit { NOW, MINUTE, HOUR, DAY, WEEK, DATE }

data class TimeAgo(val unit: TimeAgoUnit, val count: Int = 0, val date: String = "")

object TimeAgoFormatter {
    private val dateFormat = DateTimeFormatter.ofPattern("uuuu.MM.dd")

    // UI が表示言語に合わせて数量文字列を選べるよう、単位を返す。
    fun format(
        postedAtMillis: Long,
        nowMillis: Long,
        zone: ZoneId = ZoneId.systemDefault(),
    ): TimeAgo {
        val minutes = (nowMillis - postedAtMillis).coerceAtLeast(0) / 60_000
        return when {
            minutes < 1 -> TimeAgo(TimeAgoUnit.NOW)
            minutes < 60 -> TimeAgo(TimeAgoUnit.MINUTE, minutes.toInt())
            minutes < 1_440 -> TimeAgo(TimeAgoUnit.HOUR, (minutes / 60).toInt())
            minutes < 10_080 -> TimeAgo(TimeAgoUnit.DAY, (minutes / 1_440).toInt())
            minutes < 40_320 -> TimeAgo(TimeAgoUnit.WEEK, (minutes / 10_080).toInt())
            else -> TimeAgo(TimeAgoUnit.DATE, date = Instant.ofEpochMilli(postedAtMillis).atZone(zone).format(dateFormat))
        }
    }
}
