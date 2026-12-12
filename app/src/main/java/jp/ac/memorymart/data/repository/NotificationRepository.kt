package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.model.AppNotification
import jp.ac.memorymart.domain.model.NotificationScope
import jp.ac.memorymart.data.sample.SampleNotifications
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal interface NotificationRepository {
    fun observeForMe(): Flow<List<AppNotification>>
    fun observeOfficial(): Flow<List<AppNotification>>
    fun observeUnreadCount(): Flow<Int>
    fun getOfficial(id: String): AppNotification?
    fun markRead(id: String)
    fun markAllRead(scope: NotificationScope)
}

internal class InMemoryNotificationRepository(
    nowMillis: Long,
    seedMyPosts: Boolean,
    showSampleNotices: Boolean = true,
) : NotificationRepository {
    private val state = MutableStateFlow(SampleNotifications.create(nowMillis, seedMyPosts).filter {
        showSampleNotices || it.kind in NotificationScope.OFFICIAL.kinds
    })

    override fun observeForMe() = observe(NotificationScope.FOR_ME)
    override fun observeOfficial() = observe(NotificationScope.OFFICIAL)
    override fun observeUnreadCount() = state.map { notices -> notices.count { !it.isRead } }.distinctUntilChanged()
    override fun getOfficial(id: String) =
        state.value.firstOrNull { it.id == id && it.kind in NotificationScope.OFFICIAL.kinds }

    override fun markRead(id: String) {
        state.update { notices -> notices.map { if (it.id == id) it.copy(isRead = true) else it } }
    }

    override fun markAllRead(scope: NotificationScope) {
        state.update { notices -> notices.map { if (it.kind in scope.kinds) it.copy(isRead = true) else it } }
    }

    private fun observe(scope: NotificationScope) =
        state.map { notices -> notices.filter { it.kind in scope.kinds } }.distinctUntilChanged()
}
