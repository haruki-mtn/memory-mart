package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.format.CommentText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryCommentRepositoryTest {
    @Test
    fun sampleCountsComeFromChronologicalCommentsOn18Posts() = runBlocking {
        val now = 1_785_000_000_000L
        val repository = InMemoryPostRepository(nowMillis = now)
        var commentedPosts = 0
        repository.feed.value.posts.forEach { post ->
            val comments = repository.comments.observeComments(post.id).first()
            assertEquals(comments.size, post.commentCount)
            if (comments.isNotEmpty()) {
                commentedPosts++
                assertTrue(!post.isSoldOut && comments.size in 1..4)
                assertEquals(comments.sortedBy { it.postedAtMillis }, comments)
                assertTrue(comments.all {
                    !it.author.isOfficial && !it.author.isMe &&
                        it.postedAtMillis in (post.postedAtMillis + 1) until now &&
                        CommentText.length(it.text) <= 60
                })
            }
        }
        assertEquals(18, commentedPosts)
    }

    @Test
    fun onlyOwnCommentsCanBeDeletedAndCountsStayInSyncWithLikes() = runBlocking {
        val repository = InMemoryPostRepository()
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
        val repository = InMemoryPostRepository()
        val post = repository.feed.value.posts.first { !it.isSoldOut }
        val soldOut = repository.feed.value.posts.first { it.isSoldOut }

        assertNull(repository.comments.addComment(post.id, "　 \n "))
        assertNull(repository.comments.addComment(post.id, "記".repeat(101)))
        assertNull(repository.comments.addComment(soldOut.id, "記憶"))
        assertNotNull(repository.comments.addComment(post.id, "🫧".repeat(100)))
    }
}
