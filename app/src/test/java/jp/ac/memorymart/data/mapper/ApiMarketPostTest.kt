package jp.ac.memorymart.data.mapper

import jp.ac.memorymart.data.api.Category
import jp.ac.memorymart.data.api.Memory as ApiMemory
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.domain.model.shelf
import jp.ac.memorymart.data.mapper.ApiPostLabels
import jp.ac.memorymart.data.mapper.resolveApiShelf
import jp.ac.memorymart.data.mapper.toMarketPost
import jp.ac.memorymart.domain.search.PostSearchEngine
import jp.ac.memorymart.domain.search.SearchFilter
import jp.ac.memorymart.domain.search.SearchSort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class ApiMarketPostTest {
    private val labels = ApiPostLabels("誰か", "あなた", "いつ", "気持ち", "%d年", "記録「%s」")
    private val me = Seller("local", "利用者", "", isMe = true)
    private val memory = ApiMemory(
        memoryId = "record-1", title = "題名", content = "本文", categoryId = "8ceb", categoryName = null,
        emotionContext = "", recordedYear = null, visibility = "public", hasPhoto = false,
        hasAudio = false, isMine = false, createdAt = null,
    )
    private val engine = PostSearchEngine(MemoryCategory.entries.associateWith { it.name }) { emptyList() }

    @Test
    fun resolvesShelfFromCatalogAndShowsUnknownOnlyInAll() {
        val resolved = memory.toMarketPost(listOf(Category("8CEB", "記憶のお届け物")), me, labels, 1)
        assertEquals(MemoryCategory.DELIVERY, resolved.shelf)
        assertEquals(MemoryCategory.SNACK, resolveApiShelf("sNaCk"))
        val unknown = memory.copy(categoryName = "写真").toMarketPost(emptyList(), me, labels, 1)
        assertNull(unknown.shelf)
        assertEquals("写真", unknown.remote?.categoryName)
        assertTrue(SearchFilter().matches(unknown))
        assertFalse(SearchFilter(setOf(MemoryCategory.CAN)).matches(unknown))
    }

    @Test
    fun mapsOnlyRecordedDetailsAndSortsUnknownYearsLast() {
        val recent = memory.copy(
            memoryId = "record-2", createdAt = "2026-12-09T10:50:00.493+09:00",
            recordedYear = 2020, emotionContext = "安心", isMine = true,
        ).toMarketPost(emptyList(), me, labels, 2)
        val older = memory.copy(memoryId = "record-3", recordedYear = 2001)
            .toMarketPost(emptyList(), me, labels, 2)
        val unknown = memory.copy(createdAt = "invalid").toMarketPost(emptyList(), me, labels, 2)
        assertEquals(Long.MIN_VALUE, unknown.postedAtMillis)
        assertTrue(unknown.memory.dialogue.isEmpty())
        assertEquals(Instant.parse("2026-12-09T01:50:00.493Z").toEpochMilli(), recent.postedAtMillis)
        assertEquals("あなた", recent.seller.displayName)
        assertEquals(listOf("2020年", "記録「安心」"), recent.memory.dialogue.map { it.answer })
        assertEquals(listOf(older, recent, unknown), engine.sort(listOf(unknown, recent, older), SearchSort.OLDEST_MEMORY))
    }
}
