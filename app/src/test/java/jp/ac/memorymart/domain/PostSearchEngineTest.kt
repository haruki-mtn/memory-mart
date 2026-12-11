package jp.ac.memorymart.domain

import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.repository.InMemoryPostRepository
import jp.ac.memorymart.data.repository.InMemorySearchHistoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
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
        companions = { listOfNotNull(SamplePosts.record(it.id)?.companions) },
    )
    private val posts = InMemoryPostRepository(nowMillis = 0L).feed.value.posts

    @Test
    fun normalizesWidthCaseKanaAndWhitespace() {
        assertEquals("abc かれー", SearchQueryNormalizer.normalize("　ＡＢＣ\tｶﾚｰ\u00a0"))
    }

    @Test
    fun matchesSampleQueriesAndRequiresEveryTermAcrossFields() {
        fun titles(query: String) = engine.matchingPosts(posts, query).map { it.memory.title }.toSet()

        assertTrue(titles("花火").containsAll(setOf("花火の夜", "川沿いの花火大会")))
        assertTrue("出せなかった手紙" in titles("手紙"))
        assertTrue(titles("ゆうと").size >= 2)
        assertTrue("父の味のカレー" in titles("かれー"))
        assertTrue("育ててくれた祖母へ" in titles("台所に明かり"))
        assertTrue("部活帰りの冷たい一本" in titles("部活の仲間 飲み物"))
        val combined = titles("夏 海")
        assertTrue(combined.isNotEmpty())
        assertEquals(titles("夏") intersect titles("海"), combined)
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
    fun suggestionsPreferPrefixesAndKeywordsHaveStableFrequencyOrder() {
        val source = posts.take(3).mapIndexed { index, post ->
            val titles = listOf("海辺の記録", "夕焼けの海", "海辺")
            val keywords = listOf(listOf("夕空", "潮"), listOf("潮", "風"), listOf("風"))
            post.copy(memory = post.memory.copy(title = titles[index], ingredients = keywords[index]))
        }
        assertEquals(listOf("海辺", "海辺の記録", "夕焼けの海"), engine.suggestions(source, "海"))
        assertEquals(listOf("潮", "風", "夕空"), engine.keywords(source))
        assertEquals(12, engine.keywords(posts).size)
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
        assertEquals(listOf("花火", "手紙"), history.history.value)
        history.add("カレー")
        history.add("かれー")
        assertEquals(listOf("かれー", "花火", "手紙"), history.history.value)
        history.remove("ｶﾚｰ")
        assertFalse("かれー" in history.history.value)
        repeat(11) { history.add(it.toString()) }
        assertEquals((10 downTo 1).map(Int::toString), history.history.value)
        history.clear()
        assertTrue(history.history.value.isEmpty())
    }
}
