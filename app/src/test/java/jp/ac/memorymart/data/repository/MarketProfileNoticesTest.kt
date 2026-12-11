package jp.ac.memorymart.data.repository

import jp.ac.memorymart.data.auth.AuthCurrentUserProvider
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.auth.AuthUser
import jp.ac.memorymart.data.auth.UnavailableAuthRepository
import jp.ac.memorymart.data.model.NotificationKind
import jp.ac.memorymart.data.model.NotificationScope
import jp.ac.memorymart.data.sample.SamplePosts
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketProfileNoticesTest {
    private val now = 1_800_000_000_000L

    @Test
    fun notificationReadsAreScopedAndDeletedPostNoticesKeepTheirTitles() = runBlocking {
        val posts = InMemoryPostRepository(nowMillis = now, seedMyPosts = true)
        val notices = InMemoryNotificationRepository(now, seedMyPosts = true)
        val personal = notices.observeForMe().first()
        val official = notices.observeOfficial().first()
        assertEquals(11, personal.size)
        assertEquals(5, official.size)
        assertEquals(6, notices.observeUnreadCount().first())
        assertEquals(personal.take(4), personal.filterNot { it.isRead })
        assertEquals(official.take(2), official.filterNot { it.isRead })
        assertEquals(personal.sortedByDescending { it.postedAtMillis }, personal)

        val myPosts = posts.feed.value.posts.filter { it.seller.isMe }
        assertEquals(listOf(7, 5), myPosts.map { it.likeCount })
        assertEquals(4, personal.count { it.kind == NotificationKind.COMMENT })
        for (post in myPosts) {
            val comments = posts.comments.observeComments(post.id).first()
            val postNotices = personal.filter { it.postId == post.id }
            assertEquals(2, comments.size)
            assertTrue(postNotices.all { it.postTitleSnapshot == post.memory.title && it.postedAtMillis > post.postedAtMillis })
            assertTrue(postNotices.count { it.kind == NotificationKind.LIKE } <= post.likeCount)
            assertEquals(comments.map { Triple(it.author, it.text, it.postedAtMillis) }.toSet(),
                postNotices.filter { it.kind == NotificationKind.COMMENT }
                    .map { Triple(it.actor, it.body, it.postedAtMillis) }.toSet(),
            )
        }

        val selected = personal.first()
        val postId = requireNotNull(selected.postId)
        assertTrue(posts.deletePost(postId))
        assertNull(posts.getPost(postId))
        notices.markRead(selected.id)
        assertEquals(selected.copy(isRead = true), notices.observeForMe().first().first())
        assertEquals(5, notices.observeUnreadCount().first())
        notices.markAllRead(NotificationScope.FOR_ME)
        assertEquals(2, notices.observeUnreadCount().first())
        assertEquals(official, notices.observeOfficial().first())
        notices.markAllRead(NotificationScope.OFFICIAL)
        assertEquals(0, notices.observeUnreadCount().first())
    }

    @Test
    fun currentNameUpdatesExistingPostsAndCommentsWithoutChangingOwnership() = runBlocking {
        val authUser = MutableStateFlow<AuthUser?>(null)
        val auth = object : AuthRepository by UnavailableAuthRepository() {
            override val currentUser = authUser
        }
        val provider = AuthCurrentUserProvider(auth, enabled = true, guestName = "あなた")
        val posts = InMemoryPostRepository(nowMillis = now, seedMyPosts = true)
        val postId = SamplePosts.MY_DETOUR_ID
        val local = requireNotNull(posts.comments.addComment(postId, "歩いた道を覚えています。"))

        authUser.value = AuthUser("uid", null, "  あさ  ")
        posts.updateCurrentSeller(provider.observeMe().first())
        val updated = requireNotNull(posts.getPost(postId))
        assertEquals("あさ", updated.seller.displayName)
        assertEquals("あさ", updated.memory.recorderProfile)
        assertEquals("あさ", posts.getSeller(local.author.id)?.displayName)
        assertEquals("あさ", posts.comments.observeComments(postId).first().last().author.displayName)

        authUser.value = authUser.value?.copy(displayName = " ")
        assertEquals("あなた", provider.currentMe.displayName)
        authUser.value = null
        posts.updateCurrentSeller(provider.observeMe().first())
        assertEquals("あなた", posts.getPost(postId)?.seller?.displayName)
        posts.comments.deleteComment(local.id)
        assertFalse(posts.comments.observeComments(postId).first().any { it.id == local.id })
        assertTrue(posts.deletePost(postId))
    }

    @Test
    fun disablingDemoPostsLeavesOnlyOfficialNotices() = runBlocking {
        val posts = InMemoryPostRepository(nowMillis = now, seedMyPosts = false)
        val notices = InMemoryNotificationRepository(now, seedMyPosts = false)
        assertTrue(posts.feed.value.posts.none { it.seller.isMe })
        assertTrue(notices.observeForMe().first().isEmpty())
        assertEquals(2, notices.observeUnreadCount().first())
    }
}
