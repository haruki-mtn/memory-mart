package jp.ac.memorymart.data.repository

import java.io.File
import java.io.IOException
import jp.ac.memorymart.domain.post.PostCategoryChoice
import jp.ac.memorymart.domain.post.PostSubmission
import jp.ac.memorymart.domain.post.PostVisibility
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test

class PostAttemptTest {
    @Test
    fun retriesUploadWithSameIdAfterFailureAndRestoration() = runBlocking {
        val writer = FakeWriter()
        var saved: PendingPost? = null
        val attempt = PostAttempt({ writer }, onPendingChanged = { saved = it })
        requireUploadFailure(attempt, draft, 1)
        assertEquals(PendingPost("memory-1", 1), saved)

        val restored = PostAttempt({ writer }, saved) { saved = it }
        assertEquals("memory-1", restored.submit(draft, 1))
        assertEquals(listOf("create:memory-1", "upload:memory-1", "upload:memory-1"), writer.calls)
        assertNull(saved)
    }

    @Test
    fun changedDraftDeletesIncompleteRecordBeforeCreatingAnother() = runBlocking {
        val writer = FakeWriter()
        val attempt = PostAttempt({ writer })
        requireUploadFailure(attempt, draft, 1)
        assertEquals("memory-2", attempt.submit(draft.copy(visibility = PostVisibility.PRIVATE), 2))
        assertEquals(
            listOf("create:memory-1", "upload:memory-1", "delete:memory-1", "create:memory-2", "upload:memory-2"),
            writer.calls,
        )
    }

    @Test
    fun failedCleanupPreventsCreatingAnotherRecord() = runBlocking {
        val writer = FakeWriter()
        var saved: PendingPost? = null
        val attempt = PostAttempt({ writer }, onPendingChanged = { saved = it })
        requireUploadFailure(attempt, draft, 1)
        writer.failDelete = true
        requireUploadFailure(attempt, draft.copy(title = "帰り道"), 2)
        assertEquals(listOf("create:memory-1", "upload:memory-1", "delete:memory-1"), writer.calls)
        assertEquals(PendingPost("memory-1", 1), saved)

        writer.failDelete = false
        attempt.discard()
        assertEquals("delete:memory-1", writer.calls.last())
        assertNull(saved)
    }

    @Test
    fun closingDuringCreationKeepsTheIdForCleanupWithoutUploading() = runBlocking {
        val creating = CompletableDeferred<Unit>()
        val response = CompletableDeferred<String>()
        val writer = object : PostWriteSession {
            var discarded: String? = null
            override suspend fun create(post: PostSubmission): String {
                creating.complete(Unit)
                return response.await()
            }
            override suspend fun complete(id: String, post: PostSubmission) {
                fail("Upload started after leaving")
            }
            override suspend fun discard(id: String) {
                discarded = id
            }
        }
        val attempt = PostAttempt({ writer })
        val job = launch { attempt.submit(draft, 1) }
        creating.await()
        job.cancel()
        response.complete("memory-1")
        job.join()
        attempt.discard()
        assertEquals("memory-1", writer.discarded)
    }

    private suspend fun requireUploadFailure(attempt: PostAttempt, post: PostSubmission, revision: Long) {
        try {
            attempt.submit(post, revision)
            fail("Expected a simulated network error")
        } catch (_: IOException) {
            // Expected.
        }
    }

    private class FakeWriter : PostWriteSession {
        val calls = mutableListOf<String>()
        private var createdCount = 0
        private var failUpload = true
        var failDelete = false

        override suspend fun create(post: PostSubmission): String =
            "memory-${++createdCount}".also { calls += "create:$it" }

        override suspend fun complete(id: String, post: PostSubmission) {
            calls += "upload:$id"
            if (failUpload) {
                failUpload = false
                throw IOException()
            }
        }

        override suspend fun discard(id: String) {
            calls += "delete:$id"
            if (failDelete) throw IOException()
        }
    }

    private val draft = PostSubmission(
        category = PostCategoryChoice("category-1", "棚", null),
        title = "冬の日",
        content = "静かな夜",
        emotion = "",
        year = null,
        visibility = PostVisibility.PUBLIC,
        photo = File("photo.jpg"),
        audio = File("audio.m4a"),
    )
}
