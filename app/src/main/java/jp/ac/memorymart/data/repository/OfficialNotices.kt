package jp.ac.memorymart.data.repository

import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.AppNotification
import jp.ac.memorymart.domain.model.NotificationKind
import jp.ac.memorymart.domain.model.Seller

internal object OfficialNotices {
    private val archive = Seller("archive", "Memory Archive（公式）", "残された記憶を整理しています。", isOfficial = true)
    private data class Official(val day: Int, val title: String, val body: String, val titleWithBrand: Int? = null)

    private val official = listOf(
        Official(1, "",
            "ここには、100年前の誰かの記憶が並んでいます。気になった記憶を、ひとつ開いてみてください。",
            titleWithBrand = R.string.market_notice_welcome),
        Official(4, "記憶の出品について",
            "写真と声を添えて、記憶を残せます。公開するか、自分だけで見るかを選べます。"),
        Official(9, "新しい記憶が、棚に並びました",
            "帰り道や家の中で過ごした時間が、棚に加わりました。誰かが覚えていた一日を、そっとのぞいてみてください。"),
        Official(16, "記憶は、失われてからでは保存できない。",
            "覚えているうちに、言葉にできることがあります。今日の小さな記憶も、100年後の誰かが触れられる形で残せます。"),
    )

    fun create(nowMillis: Long): List<AppNotification> =
        official.mapIndexed { index, notice ->
            AppNotification(
                id = "official-${notice.day}", kind = NotificationKind.OFFICIAL, actor = archive,
                title = notice.title, body = notice.body, postedAtMillis = nowMillis - notice.day * 86_400_000L,
                isRead = index >= 2,
                titleWithBrand = notice.titleWithBrand,
            )
        }
}
