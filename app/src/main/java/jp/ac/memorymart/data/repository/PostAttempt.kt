package jp.ac.memorymart.data.repository

import jp.ac.memorymart.domain.post.PostSubmission
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal data class PendingPost(val id: String, val draftRevision: Long)

internal class PostAttempt(
    private val begin: () -> PostWriteSession,
    restored: PendingPost? = null,
    private val onPendingChanged: (PendingPost?) -> Unit = {},
) {
    private var session: PostWriteSession? = null
    private var pending = restored
        set(value) {
            field = value
            onPendingChanged(value)
        }

    suspend fun submit(post: PostSubmission, draftRevision: Long): String {
        val writer = session ?: begin().also { session = it }
        if (pending?.draftRevision != draftRevision) discard()
        currentCoroutineContext().ensureActive()

        val active = pending ?: withContext(NonCancellable) {
            // Observe the create response even when the screen closes during this request.
            PendingPost(writer.create(post), draftRevision).also { pending = it }
        }
        currentCoroutineContext().ensureActive()
        writer.complete(active.id, post)
        pending = null
        return active.id
    }

    suspend fun discard() {
        val active = pending ?: return
        withContext(NonCancellable) {
            val writer = session ?: begin().also { session = it }
            writer.discard(active.id)
            pending = null
        }
    }
}
