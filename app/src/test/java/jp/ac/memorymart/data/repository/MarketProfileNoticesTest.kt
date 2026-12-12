package jp.ac.memorymart.data.repository

import jp.ac.memorymart.data.auth.AuthCurrentUserProvider
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.auth.AuthUser
import jp.ac.memorymart.data.auth.UnavailableAuthRepository
import jp.ac.memorymart.domain.model.NotificationScope
import jp.ac.memorymart.TestFixtures
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketProfileNoticesTest {
    private val now = 1_800_000_000_000L

    @Test
    fun notificationReadsAreScopedAndNoticesKeepTheirTitles() = runBlocking {
        val notices = InMemoryNotificationRepository(now)
        val official = notices.observeOfficial().first()
        assertTrue(notices.observeForMe().first().isEmpty())
        assertEquals(listOf("official-1", "official-4", "official-9", "official-16"), official.map { it.id })
        assertEquals(listOf(1L, 4L, 9L, 16L).map { now - it * 86_400_000L }, official.map { it.postedAtMillis })
        assertEquals(listOf(false, false, true, true), official.map { it.isRead })
        assertEquals(2, notices.observeUnreadCount().first())
        assertEquals(listOf(
            "",
            "記憶の出品について",
            "新しい記憶が、棚に並びました",
            "記憶は、失われてからでは保存できない。",
        ), official.map { it.title })
        assertEquals(jp.ac.memorymart.R.string.market_notice_welcome, official.first().titleWithBrand)

        notices.markAllRead(NotificationScope.FOR_ME)
        assertEquals(official, notices.observeOfficial().first())
        assertEquals(2, notices.observeUnreadCount().first())
        val selected = official.first()
        notices.markRead(selected.id)
        assertEquals(selected.copy(isRead = true), notices.getOfficial(selected.id))
        assertEquals(1, notices.observeUnreadCount().first())
        notices.markAllRead(NotificationScope.OFFICIAL)
        assertEquals(0, notices.observeUnreadCount().first())
        assertEquals(official.map { it.copy(isRead = true) }, notices.observeOfficial().first())
    }

    @Test
    fun currentNameUpdatesExistingPostsAndCommentsWithoutChangingOwnership() = runBlocking {
        val authUser = MutableStateFlow<AuthUser?>(null)
        val auth = object : AuthRepository by UnavailableAuthRepository() {
            override val currentUser = authUser
        }
        val provider = AuthCurrentUserProvider(auth, enabled = true, guestName = "あなた")
        val posts = InMemoryPostRepository(TestFixtures.commentFeed)
        val postId = TestFixtures.ownPost.id
        val local = requireNotNull(posts.comments.addComment(postId, "歩いた道を覚えています。"))

        authUser.value = AuthUser("uid", null, "  記録者名  ")
        posts.updateCurrentSeller(provider.observeMe().first())
        val updated = requireNotNull(posts.getPost(postId))
        assertEquals("記録者名", updated.seller.displayName)
        assertEquals("記録者名", updated.memory.recorderProfile)
        assertEquals("記録者名", posts.getSeller(local.author.id)?.displayName)
        assertEquals("記録者名", posts.comments.observeComments(postId).first().last().author.displayName)

        authUser.value = authUser.value?.copy(displayName = " ")
        assertEquals("あなた", provider.currentMe.displayName)
        authUser.value = null
        posts.updateCurrentSeller(provider.observeMe().first())
        assertEquals("あなた", posts.getPost(postId)?.seller?.displayName)
        posts.comments.deleteComment(local.id)
        assertFalse(posts.comments.observeComments(postId).first().any { it.id == local.id })
    }

    @Test
    fun emptyLocalStoreHasNoPostsAndOnlyOfficialNoticesAreAvailable() = runBlocking {
        val posts = InMemoryPostRepository()
        val notices = InMemoryNotificationRepository(now)
        assertTrue(posts.feed.value.posts.isEmpty())
        assertTrue(notices.observeForMe().first().isEmpty())
        assertEquals(2, notices.observeUnreadCount().first())
    }
}
