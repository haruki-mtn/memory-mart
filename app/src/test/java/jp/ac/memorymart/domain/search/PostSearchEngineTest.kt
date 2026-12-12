package jp.ac.memorymart.domain.search

import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.data.repository.InMemorySearchHistoryRepository
import jp.ac.memorymart.TestFixtures
import jp.ac.memorymart.domain.search.PostSearchEngine
import jp.ac.memorymart.domain.search.SearchFilter
import jp.ac.memorymart.domain.search.SearchQueryNormalizer
import jp.ac.memorymart.domain.search.SearchSort
import jp.ac.memorymart.domain.search.SellerKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostSearchEngineTest {
    private val engine = PostSearchEngine(
        mapOf(
            MemoryCategory.DRINK to "飲み物",
            MemoryCategory.SNACK to "スナック",
            MemoryCategory.CAN to "缶詰",
            MemoryCategory.DELIVERY to "お届け物",
        ),
        companions = { if (it == TestFixtures.windowPost) listOf("友人と一緒") else emptyList() },
    )
    private val posts = TestFixtures.searchPosts

    @Test
    fun normalizesWidthCaseKanaAndWhitespace() {
        assertEquals("abc かれー", SearchQueryNormalizer.normalize("　ＡＢＣ\tｶﾚｰ\u00a0"))
    }

    @Test
    fun matchesQueriesAndRequiresEveryTermAcrossFields() {
        fun titles(query: String) = engine.matchingPosts(posts, query).map { it.memory.title }.toSet()

        assertEquals(setOf("朝の窓", "雨の窓", "白い手紙", "昼の食卓"), titles("窓"))
        assertTrue("白い手紙" in titles("手紙"))
        assertTrue(titles("記録者").size >= 2)
        assertTrue("昼の食卓" in titles("かれー"))
        assertTrue("白い手紙" in titles("台所に明かり"))
        assertEquals(setOf("朝の窓"), titles("友人と一緒 飲み物"))
        val combined = titles("朝の窓 光")
        assertTrue(combined.isNotEmpty())
        assertEquals(titles("朝の窓") intersect titles("光"), combined)
    }

    @Test
    fun soldOutMatchesOnlyTitleAndNeverPassesAnActiveCategory() {
        val soldOut = posts.filter { it.isSoldOut }
        assertEquals(2, soldOut.size)
        assertEquals(listOf("母の声"), engine.matchingPosts(soldOut, "母の声").map { it.memory.title })
        assertTrue(engine.matchingPosts(soldOut, "Memory Archive").isEmpty())
        assertTrue(soldOut.none { SearchFilter(MemoryCategory.entries.toSet()).matches(it) })
        assertTrue(soldOut.none { SearchFilter(excludeSoldOut = true).matches(it) })
        assertTrue(soldOut.all { SearchFilter(sellerKind = SellerKind.OFFICIAL).matches(it) })
    }

    @Test
    fun sortsByRecordedMonthAndUsesNewestToBreakLikeCountTies() {
        val oldest = engine.sort(posts, SearchSort.OLDEST_MEMORY)
        assertEquals("2025年12月", oldest.first().memory.recordedAt)
        assertEquals(2, oldest.takeLast(2).count { it.isSoldOut })
        val january = oldest.indexOfFirst { it.memory.recordedAt == "2026年1月" }
        val october = oldest.indexOfFirst { it.memory.recordedAt == "2026年10月" }
        assertTrue(january in 0 until october)
        val equalLikes = posts.map { it.copy(likeCount = 1) }.reversed()
        assertEquals(posts.map { it.postedAtMillis }, engine.sort(equalLikes, SearchSort.MOST_LIKED).map { it.postedAtMillis })
    }

    @Test
    fun historySupportsNormalizedDeduplicationRecencyAndDeletion() {
        val history = InMemorySearchHistoryRepository()
        assertTrue(history.history.value.isEmpty())
        history.add("窓")
        history.add("灯り")
        history.add("カレー")
        history.add("かれー")
        assertEquals(listOf("かれー", "灯り", "窓"), history.history.value)
        history.remove("ｶﾚｰ")
        assertFalse("かれー" in history.history.value)
        repeat(11) { history.add(it.toString()) }
        assertEquals((10 downTo 1).map(Int::toString), history.history.value)
        history.clear()
        assertTrue(history.history.value.isEmpty())
    }
}
