package jp.ac.memorymart.data.api

import jp.ac.memorymart.domain.model.TagFilter
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MemorySearchTest {
    @Test
    fun sendsOneCommaSeparatedParameterPerGroupWithoutKeyword() {
        val filter = TagFilter(setOf("c02", "c03"), setOf("e01", "e03"))
        val path = MemoryApi.searchPath("  ", filter)
        val url = "https://example.invalid$path".toHttpUrl()
        assertEquals("/search", url.encodedPath)
        assertNull(url.queryParameter("q"))
        assertEquals(listOf("c02,c03"), url.queryParameterValues("contentId"))
        assertEquals(listOf("e01,e03"), url.queryParameterValues("emotionId"))
    }

    @Test
    fun preservesKeywordAndOmitsEmptyGroups() {
        val path = MemoryApi.searchPath("夏 & 海+空", TagFilter(emotions = setOf("e01")))
        val url = "https://example.invalid$path".toHttpUrl()
        assertEquals("夏 & 海+空", url.queryParameter("q"))
        assertNull(url.queryParameter("contentId"))
        assertEquals("e01", url.queryParameter("emotionId"))
    }
}
