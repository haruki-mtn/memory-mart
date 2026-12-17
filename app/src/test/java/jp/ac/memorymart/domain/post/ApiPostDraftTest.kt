package jp.ac.memorymart.domain.post

import java.io.File
import jp.ac.memorymart.domain.model.MemoryPhoto
import jp.ac.memorymart.domain.model.TagOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApiPostDraftTest {
    private val draft = ApiPostDraft(
        fields = mapOf(PostField.TITLE to "朝の窓"),
        photo = MemoryPhoto("", "", File("photo.jpg")),
        audio = File("audio.m4a"),
    )

    @Test
    fun keepsSelectedTagsIndependentOfVisibilityAndPrice() {
        val tagged = draft.copy(
            contentTag = TagOption("c01", "日常"), emotionTag = TagOption("e01", "嬉しい"),
            visibility = PostVisibility.PRIVATE, price = "500",
        )
        val submission = requireNotNull(PostDraftValidator.submission(tagged))
        assertEquals("c01", submission.contentTag?.id)
        assertEquals("e01", submission.emotionTag?.id)
        assertEquals(PostVisibility.PRIVATE, submission.visibility)
        assertEquals(500, submission.price)
    }

    @Test
    fun emptyContentAndDefaultPriceAreAccepted() {
        val submission = requireNotNull(PostDraftValidator.submission(draft))
        assertEquals("", submission.content)
        assertEquals(0, submission.price)
        assertNull(PostDraftValidator.submission(draft.edit(PostField.TITLE, " ")))
    }

    @Test
    fun acceptsNonNegativeYenWithoutTruncatingOverflow() {
        for (price in listOf(0, 500, Int.MAX_VALUE)) {
            assertEquals(price, PostDraftValidator.submission(draft.copy(price = price.toString()))?.price)
        }
        for (invalid in listOf("-1", "1.5", "500円", " ", "2147483648", "10000000000")) {
            assertNull(PostDraftValidator.submission(draft.copy(price = invalid)))
        }
    }
}
