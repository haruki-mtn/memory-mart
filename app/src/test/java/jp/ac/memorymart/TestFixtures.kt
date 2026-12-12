package jp.ac.memorymart

import jp.ac.memorymart.data.repository.PostFeed
import jp.ac.memorymart.domain.model.Comment
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.MemoryPhoto
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.domain.model.Seller

internal object TestFixtures {
    val me = Seller("me", "あなた", "", isMe = true)
    val author = Seller("writer", "記録者", "")
    val archive = Seller("archive", "Memory Archive（公式）", "", isOfficial = true)
    val photo = MemoryPhoto("fixture_photo", "窓の写真")
    val memory = Memory(
        id = "window", category = MemoryCategory.DRINK, motif = PackageMotif.ORANGE,
        title = "朝の窓", recordNo = "MM-2026-T0001", recorderProfile = author.displayName,
        place = "窓辺", tags = listOf("朝"), recordedAt = "2026年1月", summary = "朝の 光が差した。",
        background = "窓を開けていた。", ingredients = listOf("窓", "光"), containsNote = "穏やか",
        photos = listOf(photo, MemoryPhoto("fixture_second_photo", "机の写真")),
        audioCaption = "風の音", dialogue = emptyList(),
    )
    val letter = memory.copy(
        id = "letter", category = MemoryCategory.DELIVERY, motif = PackageMotif.ENVELOPE,
        title = "白い手紙", summary = "台所に明かりがともった。", letterBody = "遠い町の灯りです。",
        recordedAt = "2025年12月", photos = emptyList(), audioCaption = null,
    )
    val windowPost = post(memory, postedAt = 50L)
    val letterPost = post(letter, postedAt = 40L)
    val lunchPost = post(
        memory.copy(id = "lunch", title = "昼の食卓", summary = "カレーを温めた。", recordedAt = "2026年10月"),
        postedAt = 30L,
    )
    val rainPost = post(
        memory.copy(id = "rain", title = "雨の窓", summary = "雨の音がした。", recordedAt = "2026年10月"),
        postedAt = 20L,
    )
    val soldOutPosts = listOf("母の声", "祖父の笑い声").mapIndexed { index, title ->
        post(memory.copy(id = "sold-out-$index", title = title), archive, 10L - index).copy(isSoldOut = true)
    }
    val searchPosts = listOf(windowPost, letterPost, lunchPost, rainPost) + soldOutPosts

    val ownPost = post(memory.copy(id = "mine", recorderProfile = me.displayName), me)
    val comment = Comment("comment-1", windowPost.id, author, "光を思い浮かべました。", 60L)
    val commentFeed = PostFeed(
        posts = listOf(windowPost.copy(commentCount = 1), ownPost) + soldOutPosts,
        commentsByPost = mapOf(windowPost.id to listOf(comment)),
        me = me,
    )

    fun post(memory: Memory, seller: Seller = author, postedAt: Long = 0L) =
        MarketPost(memory.id, seller, memory, likeCount = 0, commentCount = 0, postedAtMillis = postedAt)
}
