package jp.ac.memorymart.data.repository

import jp.ac.memorymart.TestFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryCommentRepositoryTest {
    @Test
    fun onlyOwnCommentsCanBeDeletedAndCountsStayInSyncWithLikes() = runBlocking {
        val repository = InMemoryPostRepository(TestFixtures.commentFeed)
        val post = repository.feed.value.posts.first { it.commentCount > 0 }
        val comments = repository.comments.observeComments(post.id)
        val original = comments.first()

        repository.comments.deleteComment(original.first().id)
        assertEquals(original, comments.first())

        repository.toggleLike(post.id)
        val added = requireNotNull(repository.comments.addComment(post.id, "  思い出しました。  "))
        assertEquals("思い出しました。", added.text)
        assertEquals(repository.currentSeller, added.author)
        assertEquals(added, comments.first().last())
        assertEquals(original.size + 1, repository.getPost(post.id)?.commentCount)
        assertEquals(post.likeCount + 1, repository.getPost(post.id)?.likeCount)
        assertTrue(post.id in repository.feed.value.likedIds)

        repository.comments.deleteComment(added.id)
        assertEquals(original, comments.first())
        assertEquals(original.size, repository.getPost(post.id)?.commentCount)
        assertEquals(post.likeCount + 1, repository.getPost(post.id)?.likeCount)
    }

    @Test
    fun rejectsBlankLongAndSoldOutComments() {
        val repository = InMemoryPostRepository(TestFixtures.commentFeed)
        val post = repository.feed.value.posts.first { !it.isSoldOut }
        val soldOut = repository.feed.value.posts.first { it.isSoldOut }

        assertNull(repository.comments.addComment(post.id, "　 \n "))
        assertNull(repository.comments.addComment(post.id, "記".repeat(101)))
        assertNull(repository.comments.addComment(soldOut.id, "記憶"))
        assertNotNull(repository.comments.addComment(post.id, "🫧".repeat(100)))
    }
}
