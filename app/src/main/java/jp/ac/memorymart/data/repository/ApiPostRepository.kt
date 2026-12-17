package jp.ac.memorymart.data.repository

import android.os.SystemClock
import jp.ac.memorymart.data.api.Memory as ApiMemory
import jp.ac.memorymart.data.api.MemoryApi
import jp.ac.memorymart.data.api.MemoryApiException
import jp.ac.memorymart.data.api.MemoryLinks
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import java.time.Instant
import jp.ac.memorymart.domain.model.TagOptions
import jp.ac.memorymart.domain.model.TagFilter
import jp.ac.memorymart.data.mapper.ApiPostLabels
import jp.ac.memorymart.domain.post.PostSubmission
import jp.ac.memorymart.data.mapper.toMarketPost
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal class PostReadException(val status: PostLoadStatus) : Exception()

internal interface TagSource {
    suspend fun tags(): TagOptions
}

internal interface CloudPosts : TagSource {
    fun start()
    suspend fun search(query: String, filter: TagFilter): List<MarketPost>
    suspend fun links(post: MarketPost, previous: MemoryLinks? = null): MemoryLinks
}

internal interface PostWriter : TagSource {
    fun begin(ownerId: String): PostWriteSession
}

internal interface PostWriteSession {
    suspend fun create(post: PostSubmission): String
    suspend fun complete(id: String, post: PostSubmission)
    suspend fun discard(id: String)
}

/** Compose and its ViewModels use this store from Main. Network calls run on IO. */
internal class ApiPostRepository(
    private val local: InMemoryPostRepository,
    private val configured: Boolean,
    private val signedInOwner: () -> String?,
    private val currentUserId: () -> String?,
    private val revision: StateFlow<Long>,
    private val labels: ApiPostLabels,
) : PostRepository by local, CloudPosts, PostWriter {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var listRequest: Deferred<Unit>? = null
    private val mediaPermits = Semaphore(4)
    private val cachedLinks = mutableMapOf<String, CachedLinks>()
    private val pendingLinks = mutableMapOf<String, LinkRequest>()
    private var remote = emptyList<ApiMemory>()
    private val incomplete = mutableSetOf<String>()
    private val verified = mutableMapOf<String, ApiMemory>()
    private val deleted = mutableSetOf<String>()
    private val deleting = mutableSetOf<String>()
    private var mutationVersion = 0L
    private var searched = emptyMap<String, ApiMemory>()
    private var likedIds = emptySet<String>()
    private var activeRevision = revision.value
    private var started = false
    private var status = if (configured) PostLoadStatus.Loading else PostLoadStatus.Unconfigured
    private var refreshError: PostLoadStatus? = null
    private val state = MutableStateFlow(local.feed.value.copy(status = status, sessionRevision = activeRevision))
    override val feed = state.asStateFlow()

    init {
        scope.launch { local.feed.collect { publish() } }
        scope.launch {
            revision.collect {
                if (activeRevision != it) {
                    activeRevision = it
                    listRequest?.cancel()
                    listRequest = null
                    remote = emptyList()
                    incomplete.clear()
                    verified.clear()
                    deleted.clear()
                    deleting.clear()
                    searched = emptyMap()
                    likedIds = emptySet()
                    cachedLinks.clear()
                    pendingLinks.clear()
                    sessionScope.coroutineContext.cancelChildren()
                    refreshError = null
                    status = PostLoadStatus.Loading
                    publish()
                    if (started) scope.launch { refresh() }
                }
            }
        }
    }

    override fun start() {
        if (started || !configured) return
        started = true
        scope.launch { refresh() }
    }

    override fun observePosts() = feed.map { it.posts }
    override fun observeLikedIds() = feed.map { it.likedIds }

    override fun getPost(id: String): MarketPost? {
        val snapshot = feed.value
        return if (activeRevision == revision.value) {
            snapshot.posts.firstOrNull { it.id == id } ?: snapshot.searchedPosts[id]
        } else null
    }

    override fun toggleLike(postId: String) {
        if (getPost(postId)?.remote != null) {
            likedIds = if (postId in likedIds) likedIds - postId else likedIds + postId
            publish()
        }
    }

    override suspend fun refresh() {
        if (!configured) return
        started = true
        val session = activeRevision
        if (session != revision.value) return
        val request = listRequest?.takeUnless { it.isCompleted }
            ?: scope.async(start = CoroutineStart.LAZY) { loadList(session) }.also { listRequest = it }
        request.await()
    }

    private suspend fun loadList(session: Long) {
        val hadList = status == PostLoadStatus.Ready
        if (!hadList) status = PostLoadStatus.Loading
        refreshError = null
        publish()
        try {
            val items = read { MemoryApi.listMemories() }
            checkSession(session)
            remote = items.filterNot { it.memoryId in deleted || it.memoryId in incomplete }
            remote.filter { it.hasPhoto && it.hasAudio }.forEach { verified.remove(it.memoryId) }
            status = PostLoadStatus.Ready
        } catch (error: PostReadException) {
            checkSession(session)
            if (hadList) refreshError = error.status else status = error.status
        } finally {
            if (session == revision.value) publish()
        }
    }

    override suspend fun tags(): TagOptions {
        val session = activeRevision
        checkSession(session)
        val options = read {
            kotlinx.coroutines.coroutineScope {
                val contents = async { MemoryApi.contents() }
                val emotions = MemoryApi.emotions()
                TagOptions(contents.await(), emotions)
            }
        }
        checkSession(session)
        return options
    }

    override suspend fun search(query: String, filter: TagFilter): List<MarketPost> {
        val session = activeRevision
        checkSession(session)
        val request = sessionScope.async { read { MemoryApi.searchMemories(query, filter) } }
        val items = try {
            request.await()
        } finally {
            request.cancel()
        }
        checkSession(session)
        val visible = items.filterNot { it.memoryId in deleted || it.memoryId in incomplete }
        searched = searched + visible.associateBy { it.memoryId }
        publish()
        return serverPosts(visible, local.currentSeller)
    }

    override suspend fun links(post: MarketPost, previous: MemoryLinks?): MemoryLinks {
        val session = post.remote?.sessionRevision ?: throw PostReadException(PostLoadStatus.Failed)
        checkSession(session)
        val id = post.id
        if (id in deleted) throw PostReadException(PostLoadStatus.Failed)
        cachedLinks[id]?.let { cached ->
            if (cached.expiresAt > SystemClock.elapsedRealtime() && cached.links !== previous) {
                return cached.links
            }
            cachedLinks.remove(id)
        }
        val request = pendingLinks[id] ?: LinkRequest(sessionScope.async {
            val links = mediaPermits.withPermit { read { MemoryApi.getDownloadLinks(id) } }
            checkSession(session)
            if (id in deleted) throw PostReadException(PostLoadStatus.Failed)
            val media = links.media.filter { it.downloadUrl.httpsOnly() != null }
            val safe = links.copy(
                media = media,
                photoUrl = media.firstOrNull { it.mediaType == "photo" }?.downloadUrl ?: links.photoUrl.httpsOnly(),
                audioUrl = media.firstOrNull { it.mediaType == "audio" }?.downloadUrl ?: links.audioUrl.httpsOnly(),
            )
            val ttl = links.expiresInSeconds.coerceIn(0L, LINK_TTL_MILLIS / 1000) * 1000
            val cached = CachedLinks(safe, SystemClock.elapsedRealtime() + ttl)
            cachedLinks[id] = cached
            sessionScope.launch {
                delay(ttl)
                if (cachedLinks[id] === cached) cachedLinks.remove(id)
            }
            safe
        }).also { pendingLinks[id] = it }
        request.waiters++
        try {
            return request.result.await().also { checkSession(session) }
        } finally {
            request.waiters--
            if (request.waiters == 0 && pendingLinks[id] === request) {
                pendingLinks.remove(id)
                request.result.cancel()
            }
        }
    }

    override fun begin(ownerId: String): PostWriteSession {
        check(configured && signedInOwner() == ownerId)
        val session = activeRevision
        checkSession(session)
        val writer = MemoryApi.signedInWriter(ownerId)
        return object : PostWriteSession {
            override suspend fun create(post: PostSubmission): String {
                checkSession(session)
                val id = writer.create(post.title, post.content, post.price, post.year,
                    post.visibility.apiValue, post.contentTag?.id, post.emotionTag?.id)
                if (session == activeRevision && session == revision.value) incomplete.add(id)
                return id
            }

            override suspend fun complete(id: String, post: PostSubmission) {
                checkSession(session)
                writer.resumeUpload(id, post.photo, post.audio)
                checkSession(session)
                incomplete.remove(id)
                verified[id] = ApiMemory(
                    contentId = post.contentTag?.id, contentName = post.contentTag?.name,
                    emotionId = post.emotionTag?.id, emotionName = post.emotionTag?.name,
                    memoryId = id, title = post.title, content = post.content, price = post.price,
                    userId = currentUserId(), recordedYear = post.year,
                    visibility = post.visibility.apiValue, hasPhoto = true, hasAudio = true, isMine = true,
                    createdAt = Instant.now().toString(),
                )
                mutationVersion++
                publish()
                scope.launch {
                    listRequest?.join()
                    refresh()
                }
            }

            override suspend fun discard(id: String) {
                try {
                    writer.deleteMemory(id)
                } catch (error: MemoryApiException) {
                    if (error.statusCode != 404) throw error
                }
                if (session == activeRevision && session == revision.value) {
                    incomplete.remove(id)
                    deleted.add(id)
                    remote = remote.filterNot { it.memoryId == id }
                    searched = searched - id
                    publish()
                }
            }
        }
    }

    override suspend fun deletePost(id: String): DeleteResult {
        val post = getPost(id) ?: return DeleteResult.Failed
        val info = post.remote ?: return DeleteResult.Failed
        if (!info.isMine || !configured || !deleting.add(id)) return DeleteResult.Failed
        val session = info.sessionRevision
        try {
            checkSession(session)
            val writer = MemoryApi.signedInWriter(checkNotNull(signedInOwner()))
            writer.deleteMemory(id)
            checkSession(session)
            deleted.add(id)
            verified.remove(id)
            remote = remote.filterNot { it.memoryId == id }
            searched = searched - id
            likedIds = likedIds - id
            cachedLinks.remove(id)
            pendingLinks.remove(id)?.result?.cancel()
            mutationVersion++
            publish()
            return DeleteResult.Deleted
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return DeleteResult.Failed
        } finally {
            if (session == activeRevision) deleting.remove(id)
        }
    }

    private fun checkSession(session: Long) {
        if (session != revision.value || session != activeRevision) throw CancellationException()
    }

    private fun publish() {
        if (activeRevision != revision.value) return
        val localFeed = local.feed.value
        state.value = localFeed.copy(
            posts = serverPosts(verified.values + remote, localFeed.me),
            mutationVersion = mutationVersion,
            likedIds = likedIds,
            status = status,
            refreshError = refreshError,
            sessionRevision = activeRevision,
            searchedPosts = serverPosts(searched.values, localFeed.me).associateBy { it.id },
        )
    }

    private fun serverPosts(items: Collection<ApiMemory>, seller: Seller): List<MarketPost> {
        return items.distinctBy { it.memoryId }.map {
            val post = it.toMarketPost(seller, labels, activeRevision)
            post.copy(likeCount = if (post.id in likedIds) 1 else 0)
        }.sortedByDescending { it.postedAtMillis }
    }

    private suspend fun <T> read(block: suspend () -> T): T {
        if (!configured) throw PostReadException(PostLoadStatus.Unconfigured)
        return try {
            withContext(Dispatchers.IO) { block() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            throw PostReadException(
                if ((error as? MemoryApiException)?.statusCode == 401) PostLoadStatus.Unauthorized
                else PostLoadStatus.Failed,
            )
        }
    }

    private class LinkRequest(val result: Deferred<MemoryLinks>, var waiters: Int = 0)
    private data class CachedLinks(val links: MemoryLinks, val expiresAt: Long)

    private companion object {
        const val LINK_TTL_MILLIS = 8 * 60 * 1000L
        fun String?.httpsOnly() = this?.takeIf { it.toHttpUrlOrNull()?.isHttps == true }
    }
}
