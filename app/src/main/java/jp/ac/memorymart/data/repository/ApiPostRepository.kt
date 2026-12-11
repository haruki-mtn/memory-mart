package jp.ac.memorymart.data.repository

import android.os.SystemClock
import jp.ac.memorymart.data.api.Category
import jp.ac.memorymart.data.api.Memory as ApiMemory
import jp.ac.memorymart.data.api.MemoryApi
import jp.ac.memorymart.data.api.MemoryApiException
import jp.ac.memorymart.data.api.MemoryLinks
import jp.ac.memorymart.data.memory.UserMemory
import jp.ac.memorymart.data.model.MarketPost
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.MemoryPhoto
import java.time.Instant
import jp.ac.memorymart.domain.ApiPostLabels
import jp.ac.memorymart.domain.PostCategoryChoice
import jp.ac.memorymart.domain.PostSubmission
import jp.ac.memorymart.domain.resolveApiShelf
import jp.ac.memorymart.domain.toMarketPost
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

internal interface CloudPosts {
    fun start()
    suspend fun search(query: String, shelf: MemoryCategory?): List<MarketPost>
    suspend fun links(post: MarketPost, previous: MemoryLinks? = null): MemoryLinks
}

internal interface PostWriter {
    suspend fun categories(): List<PostCategoryChoice>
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
    private val revision: StateFlow<Long>,
    private val labels: ApiPostLabels,
) : PostRepository by local, CloudPosts, PostWriter {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var listRequest: Deferred<Unit>? = null
    private val mediaPermits = Semaphore(4)
    private val cachedLinks = mutableMapOf<String, CachedLinks>()
    private val pendingLinks = mutableMapOf<String, LinkRequest>()
    private var categories = emptyList<Category>()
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
                    categories = emptyList()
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
        return local.getPost(id) ?: if (activeRevision == revision.value) {
            snapshot.posts.firstOrNull { it.id == id } ?: snapshot.searchedPosts[id]
        } else null
    }

    override fun toggleLike(postId: String) {
        if (local.getPost(postId) != null) {
            local.toggleLike(postId)
        } else if (getPost(postId)?.remote != null) {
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
            val (items, catalog) = read {
                val items = MemoryApi.listMemories()
                items to readCategories()
            }
            checkSession(session)
            remote = items.filterNot { it.memoryId in deleted || it.memoryId in incomplete }
            remote.filter { it.hasPhoto && it.hasAudio }.forEach { verified.remove(it.memoryId) }
            categories = catalog ?: categories
            status = PostLoadStatus.Ready
        } catch (error: PostReadException) {
            checkSession(session)
            if (hadList) refreshError = error.status else status = error.status
        } finally {
            if (session == revision.value) publish()
        }
    }

    override suspend fun search(query: String, shelf: MemoryCategory?): List<MarketPost> {
        val session = activeRevision
        checkSession(session)
        val knownCategories = categories
        val request = sessionScope.async {
            read {
                val catalog = if (shelf != null && knownCategories.isEmpty()) readCategories().orEmpty()
                    else knownCategories
                val categoryId = shelf?.let {
                    catalog.filter { category -> resolveApiShelf(category.categoryId, category.name) == it }
                        .singleOrNull()?.categoryId
                }
                MemoryApi.searchMemories(query, categoryId) to catalog
            }
        }
        val (items, catalog) = try {
            request.await()
        } finally {
            request.cancel()
        }
        checkSession(session)
        if (catalog.isNotEmpty()) categories = catalog
        val visible = items.filterNot { it.memoryId in deleted || it.memoryId in incomplete }
        searched = searched + visible.associateBy { it.memoryId }
        publish()
        return serverPosts(visible, local.feed.value)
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
            val safe = MemoryLinks(links.photoUrl.httpsOnly(), links.audioUrl.httpsOnly())
            val cached = CachedLinks(safe, SystemClock.elapsedRealtime() + LINK_TTL_MILLIS)
            cachedLinks[id] = cached
            sessionScope.launch {
                delay(LINK_TTL_MILLIS)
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

    override suspend fun categories(): List<PostCategoryChoice> {
        val session = activeRevision
        checkSession(session)
        val catalog = read { MemoryApi.listCategories() }
        checkSession(session)
        categories = catalog
        publish()
        return catalog.distinctBy { it.categoryId }.map {
            PostCategoryChoice(it.categoryId, it.name.ifBlank { it.categoryId }, resolveApiShelf(it.categoryId, it.name))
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
                val id = writer.create(post.title, post.content, post.category.id, post.emotion, post.year, post.visibility.apiValue)
                if (session == activeRevision && session == revision.value) incomplete.add(id)
                return id
            }

            override suspend fun complete(id: String, post: PostSubmission) {
                checkSession(session)
                writer.resumeUpload(id, post.photo, post.audio)
                checkSession(session)
                incomplete.remove(id)
                verified[id] = ApiMemory(
                    memoryId = id, title = post.title, content = post.content, categoryId = post.category.id,
                    categoryName = post.category.name, emotionContext = post.emotion, recordedYear = post.year,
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

    override fun addPost(post: MarketPost, record: UserMemory): Boolean = false
    override fun addPost(post: MarketPost, record: UserMemory, thumbnail: MemoryPhoto?): Boolean = false

    override suspend fun deletePost(id: String): Boolean {
        val post = getPost(id) ?: return false
        val info = post.remote ?: return false
        if (!info.isMine || !configured || !deleting.add(id)) return false
        val session = info.sessionRevision
        try {
            checkSession(session)
            val writer = MemoryApi.signedInWriter(checkNotNull(signedInOwner()))
            try {
                writer.deleteMemory(id)
            } catch (error: MemoryApiException) {
                if (error.statusCode != 404) throw error
            }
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
            return true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            return false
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
            posts = localFeed.posts + serverPosts(verified.values + remote, localFeed),
            mutationVersion = mutationVersion,
            likedIds = localFeed.likedIds + likedIds,
            status = status,
            refreshError = refreshError,
            sessionRevision = activeRevision,
            searchedPosts = serverPosts(searched.values, localFeed).associateBy { it.id },
        )
    }

    private fun serverPosts(items: Collection<ApiMemory>, localFeed: PostFeed): List<MarketPost> {
        val localIds = localFeed.posts.mapTo(hashSetOf()) { it.id }
        return items.distinctBy { it.memoryId }.filterNot { it.memoryId in localIds }.map {
            val post = it.toMarketPost(categories, localFeed.me, labels, activeRevision)
            post.copy(likeCount = if (post.id in likedIds) 1 else 0)
        }.sortedByDescending { it.postedAtMillis }
    }

    private suspend fun readCategories(): List<Category>? = try {
        MemoryApi.listCategories()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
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
