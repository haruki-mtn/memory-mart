package jp.ac.memorymart.ui.preview

import jp.ac.memorymart.domain.model.AppNotification
import jp.ac.memorymart.domain.model.Comment
import jp.ac.memorymart.domain.model.DeliveryInfo
import jp.ac.memorymart.domain.model.DeliveryStatus
import jp.ac.memorymart.domain.model.DialogueEntry
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.domain.model.PackageShape
import jp.ac.memorymart.domain.model.NotificationKind
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.domain.model.RemotePostInfo
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.domain.model.SoldOutItem
import jp.ac.memorymart.domain.model.TagOption
import jp.ac.memorymart.domain.model.TagOptions

internal object PreviewData {
    val tagOptions = TagOptions(
        contents = listOf(TagOption("preview-day", "日常"), TagOption("preview-trip", "旅")),
        emotions = listOf(TagOption("preview-joy", "嬉しい"), TagOption("preview-calm", "穏やか")),
    )
    val me = Seller("me", "あなた", "", isMe = true)
    val seller = Seller("preview-seller", "誰かの記憶", "")
    val archive = Seller("preview-archive", "Memory Archive（公式）", "残された記憶を整理しています。", isOfficial = true)
    private val postedAt = 1_794_803_000_000L

    val drink = post("drink", PackageMotif.ORANGE, "朝の窓", "ガラスに朝の光がさした。", hasAudio = true)
    val snack = post("snack", PackageMotif.TOAST, "昼休み", "椅子を並べて休んだ。")
    val can = post("can", PackageMotif.KEY, "小さな鍵", "机の引き出しに鍵をしまった。", author = me)
    val delivery = post("delivery", PackageMotif.ENVELOPE, "遠くの灯り", "向こう岸に灯りがともった。")
    val posts = listOf(drink, snack, can, delivery)
    val letter = delivery.memory.copy(
        letterBody = "今日も、向こう岸に灯りがともりました。",
        delivery = DeliveryInfo("遠くの誰か", DeliveryStatus.IN_TRANSIT),
    )
    val undelivered = letter.copy(delivery = DeliveryInfo("遠くの誰か", DeliveryStatus.NOT_SHIPPED))

    val soldOutItems = listOf(
        SoldOutItem("preview-sold-out-can", "母の声", PackageShape.CAN),
        SoldOutItem("preview-sold-out-drink", "祖父の笑い声", PackageShape.BOTTLE),
    )
    val soldOut = soldOutItems.first().let { item ->
        can.copy(
            id = item.id,
            seller = archive,
            memory = can.memory.copy(
                id = item.id, title = item.title, recorderProfile = "", recordedAt = "", summary = "",
                ingredients = emptyList(), containsNote = "", dialogue = emptyList(),
            ),
            isSoldOut = true,
            remote = null,
        )
    }

    val comments = listOf(
        "光の色が目に浮かびます。",
        "窓を開けたときの空気を思い出しました。",
        "静かな朝の場面ですね。",
        "短い言葉から、部屋の様子が伝わってきました。",
    ).mapIndexed { index, text -> Comment("preview-comment-$index", drink.id, seller, text, index.toLong()) }

    val officialNotice = AppNotification(
        id = "preview-official", kind = NotificationKind.OFFICIAL, actor = archive,
        title = "記憶について", body = "気になる記憶を開けます。", postedAtMillis = postedAt, isRead = false,
    )
    val personalNotice = AppNotification(
        id = "preview-personal", kind = NotificationKind.COMMENT, actor = seller,
        postId = can.id, postTitleSnapshot = can.memory.title, body = comments.first().text,
        postedAtMillis = postedAt, isRead = false,
    )
    val searchHistory = listOf("窓", "灯り")

    private fun post(
        id: String,
        motif: PackageMotif,
        title: String,
        summary: String,
        author: Seller = seller,
        hasAudio: Boolean = false,
    ): MarketPost {
        val postId = "preview-$id"
        val memory = Memory(
            id = postId, motif = motif, title = title, recordNo = "MM-2026-P0001",
            recorderProfile = author.displayName, place = "", tags = emptyList(), recordedAt = "2026年",
            summary = summary, background = "", ingredients = listOf("光"), containsNote = "穏やか",
            photos = emptyList(), audioCaption = if (hasAudio) "朝の記録" else null,
            dialogue = listOf(
                DialogueEntry("いつの記憶ですか。", "記録によると、2026年の記憶です。", true),
                DialogueEntry("どこでの記憶ですか。", "記録がありません。", false),
            ),
        )
        return MarketPost(
            id = postId, seller = author, memory = memory, likeCount = 0, commentCount = 0,
            postedAtMillis = postedAt,
            remote = RemotePostInfo(null, 500, 2026, false, hasAudio, 0L, isMine = author.isMe),
        )
    }
}
