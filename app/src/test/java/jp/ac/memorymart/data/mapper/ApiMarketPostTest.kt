package jp.ac.memorymart.data.mapper

import jp.ac.memorymart.data.api.Memory as ApiMemory
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.mapper.ApiPostLabels
import jp.ac.memorymart.data.mapper.toMarketPost
import jp.ac.memorymart.domain.search.PostSearchEngine
import jp.ac.memorymart.domain.search.SearchSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ApiMarketPostTest {
    private val labels = ApiPostLabels("誰か", "あなた", "いつ", "%d年")
    private val me = Seller("local", "利用者", "", isMe = true)
    private val memory = ApiMemory(
        memoryId = "record-1", title = "題名", content = "本文", userId = "0001", price = 500,
        recordedYear = null, visibility = "public", hasPhoto = false,
        hasAudio = false, isMine = false, createdAt = null,
    )
    private val engine = PostSearchEngine()

    @Test
    fun preservesProductAndOptionalTagNamesInDisplayOrder() {
        val tagged = memory.copy(
            productId = "p01", contentId = "c01", contentName = "日常",
            emotionId = "e02", emotionName = "楽しい",
        )
        val post = tagged.toMarketPost(me, labels, 1)
        assertEquals("p01", post.remote?.productId)
        assertEquals("c01", post.remote?.contentId)
        assertEquals("e02", post.remote?.emotionId)
        assertEquals(listOf("日常", "楽しい"), post.memory.tags)
        assertTrue(memory.toMarketPost(me, labels, 1).memory.tags.isEmpty())
        val single = tagged.copy(contentId = null, contentName = null)
        assertEquals(listOf("楽しい"), single.toMarketPost(me, labels, 1).memory.tags)
    }

    @Test
    fun preservesPriceAndUserIdIncludingLeadingZeros() {
        val post = memory.toMarketPost(me, labels, 1)
        assertEquals("0001", post.remote?.userId)
        assertEquals(500, post.remote?.price)
        assertFalse(post.seller.isMe)
        assertNull(memory.copy(userId = null).toMarketPost(me, labels, 1).remote?.userId)
    }

    @Test
    fun mapsOnlyRecordedDetailsAndSortsUnknownYearsLast() {
        val recent = memory.copy(
            memoryId = "record-2", createdAt = "2026-12-09T10:50:00.493+09:00",
            recordedYear = 2020, isMine = true,
        ).toMarketPost(me, labels, 2)
        val older = memory.copy(memoryId = "record-3", recordedYear = 2001)
            .toMarketPost(me, labels, 2)
        val unknown = memory.copy(createdAt = "invalid").toMarketPost(me, labels, 2)
        assertEquals(Long.MIN_VALUE, unknown.postedAtMillis)
        assertTrue(unknown.memory.dialogue.isEmpty())
        assertEquals(Instant.parse("2026-12-09T01:50:00.493Z").toEpochMilli(), recent.postedAtMillis)
        assertEquals("あなた", recent.seller.displayName)
        assertEquals(listOf("2020年"), recent.memory.dialogue.map { it.answer })
        assertEquals(listOf(older, recent, unknown), engine.sort(listOf(unknown, recent, older), SearchSort.OLDEST_MEMORY))
    }
}
