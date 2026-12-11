package jp.ac.memorymart.data.sample

import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.AppNotification
import jp.ac.memorymart.data.model.NotificationKind

internal object SampleNotifications {
    private data class Like(val postId: String, val actorId: String, val minutesAgo: Long)
    private data class Official(val day: Int, val title: String, val body: String, val titleWithBrand: Int? = null)

    private val likes = listOf(
        Like(SamplePosts.MY_DETOUR_ID, "haru", 2820),
        Like(SamplePosts.MY_DETOUR_ID, "yuto", 1740),
        Like(SamplePosts.MY_DETOUR_ID, "kaori", 670),
        Like(SamplePosts.MY_LETTER_ID, "mizuki", 245),
        Like(SamplePosts.MY_LETTER_ID, "kotone", 185),
        Like(SamplePosts.MY_LETTER_ID, "ryo", 90),
        Like(SamplePosts.MY_LETTER_ID, "haru", 25),
    )

    private val official = listOf(
        Official(1, "",
            "ここには、100年前の誰かの記憶が並んでいます。気になった記憶を、ひとつ開いてみてください。",
            titleWithBrand = R.string.market_notice_welcome),
        Official(4, "記憶の出品について",
            "その場の感覚は飲み物へ、何気ない日常はスナックへ。しまっておいた記憶は缶詰へ、誰かに届けたい記憶はお届け物へ。価格はすべて¥0です。"),
        Official(9, "新しい記憶が、棚に並びました",
            "帰り道や家の中で過ごした時間が、棚に加わりました。誰かが覚えていた一日を、そっとのぞいてみてください。"),
        Official(16, "記憶は、失われてからでは保存できない。",
            "覚えているうちに、言葉にできることがあります。今日の小さな記憶も、100年後の誰かが触れられる形で残せます。"),
        Official(30, "モックアップ版についてのお知らせ",
            "出品した内容は、アプリを閉じると消えます。記憶を残す流れを、この版で体験できます。"),
    )

    fun create(nowMillis: Long, seedMyPosts: Boolean): List<AppNotification> {
        val announcements = official.mapIndexed { index, notice ->
            AppNotification(
                id = "official-${notice.day}", kind = NotificationKind.OFFICIAL, actor = SamplePosts.archive,
                title = notice.title, body = notice.body, postedAtMillis = nowMillis - notice.day * 86_400_000L,
                isRead = index >= 2,
                titleWithBrand = notice.titleWithBrand,
            )
        }
        if (!seedMyPosts) return announcements

        val demoPosts = SamplePosts.createMine(nowMillis).map { it.first }
        val titles = demoPosts.associate { it.id to it.memory.title }
        val actors = SamplePosts.communitySellers.associateBy { it.id }
        val commentNotices = SampleComments.createForMine(demoPosts, nowMillis).values.flatten().map { comment ->
            AppNotification(
                id = comment.id, kind = NotificationKind.COMMENT, actor = comment.author,
                postId = comment.postId, postTitleSnapshot = titles.getValue(comment.postId),
                body = comment.text, postedAtMillis = comment.postedAtMillis,
            )
        }
        val likeNotices = likes.map { like ->
            AppNotification(
                id = "like-${like.postId}-${like.actorId}", kind = NotificationKind.LIKE,
                actor = actors.getValue(like.actorId), postId = like.postId,
                postTitleSnapshot = titles.getValue(like.postId), postedAtMillis = nowMillis - like.minutesAgo * 60_000L,
            )
        }
        return (commentNotices + likeNotices).sortedByDescending { it.postedAtMillis }
            .mapIndexed { index, notice -> notice.copy(isRead = index >= 4) } + announcements
    }
}
