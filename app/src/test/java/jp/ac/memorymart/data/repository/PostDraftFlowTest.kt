package jp.ac.memorymart.data.repository

import java.io.File
import java.time.YearMonth
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.MemoryPhoto
import jp.ac.memorymart.data.model.PackageMotif
import jp.ac.memorymart.domain.DraftField
import jp.ac.memorymart.domain.PostDraft
import jp.ac.memorymart.domain.PostSearchEngine
import jp.ac.memorymart.domain.RecordedAnswers
import jp.ac.memorymart.domain.RequiredDraftItem
import jp.ac.memorymart.domain.relatedMarketPosts
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PostDraftFlowTest {
    @Test
    fun trimsDeliveryFieldsAndResetsMotifWhenCategoryChanges() {
        val draft = PostDraft(currentMonth = YearMonth.of(2026, 12))
            .selectCategory(MemoryCategory.DRINK)
            .copy(motif = PackageMotif.SNOWFLAKE)
            .selectCategory(MemoryCategory.DELIVERY)
            .edit(DraftField.TITLE, "  冬の日  ")
            .edit(DraftField.SUMMARY, "  \n 帰り道 \n")
            .edit(DraftField.DESTINATION, "　")
        assertEquals(PackageMotif.HOURGLASS, draft.motif)
        assertEquals(RequiredDraftItem.DESTINATION, draft.missingItem)
        val completed = draft.edit(DraftField.DESTINATION, " 自分 ")
            .edit(DraftField.LETTER, " 冬の手紙 ")
            .edit(DraftField.KEYWORD, " 初雪 ").addKeyword()
            .edit(DraftField.KEYWORD, "初雪").addKeyword()
        assertFalse(completed.copy(processing = true).canSubmit)
        val (post, _) = requireNotNull(completed.toPost(InMemoryPostRepository().currentSeller))
        assertEquals("冬の日", post.memory.title)
        assertEquals("帰り道", post.memory.summary)
        assertEquals("自分", post.memory.delivery?.to)
        assertEquals("冬の手紙", post.memory.letterBody)
        assertEquals(listOf("初雪"), post.memory.ingredients)
        assertTrue(Regex("MM-2026-U[A-Z0-9]{5}").matches(post.memory.recordNo))
        assertEquals("❄️".repeat(10), draft.edit(DraftField.TITLE, "❄️".repeat(11)).value(DraftField.TITLE))
    }

    @Test
    fun publishedPostIsSearchableAndDeletionRemovesItsRelatedState() = runBlocking {
        val now = 1_800_000_000_000L
        val repository = InMemoryPostRepository(nowMillis = now)
        val photo = File.createTempFile("market-photo-", ".jpg")
        val thumbnail = File.createTempFile("market-thumbnail-", ".jpg")
        try {
            val draft = PostDraft().selectCategory(MemoryCategory.DRINK)
                .edit(DraftField.TITLE, "冬の風")
                .edit(DraftField.SUMMARY, "静かな夜")
                .edit(DraftField.COMPANIONS, "夜道の友人")
                .edit(DraftField.KEYWORD, "木枯らし").addKeyword()
                .copy(
                    photos = listOf(MemoryPhoto("", "写真", photo)),
                    thumbnail = MemoryPhoto("", "写真", thumbnail),
                )
            val (post, record) = requireNotNull(draft.toPost(repository.currentSeller, now))
            assertTrue(repository.addPost(post.copy(thumbnail = null), record, thumbnail = post.thumbnail))
            assertFalse(repository.addPost(post, record))
            val posts = repository.observePosts().first()
            assertEquals(post.id, posts.first().id)
            assertEquals(thumbnail, posts.first().thumbnail?.localFile)
            assertEquals(listOf(photo), posts.first().memory.photos.map { it.localFile })
            val other = posts.first { it.seller != post.seller && it.memory.category == post.memory.category }
            assertEquals(post.id, relatedMarketPosts(other, posts).byCategory.first().id)
            assertNotNull(repository.getSeller(post.seller.id))
            val engine = PostSearchEngine(MemoryCategory.entries.associateWith { it.name }) { candidate ->
                listOfNotNull(repository.getRecord(candidate.id)?.companions)
            }
            assertEquals(listOf(post), engine.matchingPosts(posts, "木枯らし 夜道の友人"))
            val savedRecord = requireNotNull(repository.getRecord(post.id))
            assertTrue(RecordedAnswers.answer(savedRecord, "誰と一緒でしたか。").hasRecord)
            assertFalse(RecordedAnswers.answer(savedRecord, "どこでの記憶ですか。").hasRecord)
            assertFalse(repository.deletePost(other.id))
            repository.toggleLike(post.id)
            assertNotNull(repository.comments.addComment(post.id, "雪の日"))
            assertTrue(repository.deletePost(post.id))
            assertNull(repository.getPost(post.id))
            assertNull(repository.getRecord(post.id))
            assertFalse(post.id in repository.observeLikedIds().first())
            assertTrue(repository.comments.observeComments(post.id).first().isEmpty())
            assertFalse(photo.exists())
            assertFalse(thumbnail.exists())
        } finally {
            photo.delete()
            thumbnail.delete()
        }
    }
}
