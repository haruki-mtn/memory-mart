package jp.ac.memorymart.ui.post

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import jp.ac.memorymart.ui.components.TagLoader
import jp.ac.memorymart.domain.model.TagOption
import java.io.File
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MemoryPhoto
import jp.ac.memorymart.data.media.PhotoStore
import jp.ac.memorymart.data.repository.PendingPost
import jp.ac.memorymart.data.repository.PostAttempt
import jp.ac.memorymart.data.repository.PostWriter
import jp.ac.memorymart.domain.post.ApiPostDraft
import jp.ac.memorymart.domain.post.PostField
import jp.ac.memorymart.domain.post.PostDraftValidator
import jp.ac.memorymart.domain.post.PostVisibility
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class PostFormState(
    val draft: ApiPostDraft = ApiPostDraft(),
    val processingPhoto: Boolean = false,
    val elapsedSeconds: Int? = null,
    val microphoneDenied: Boolean = false,
    val sending: Boolean = false,
    val sendFailed: Boolean = false,
    val postedId: String? = null,
) {
    val editable get() = !sending && postedId == null
    val canSubmit get() = editable && !processingPhoto && elapsedSeconds == null &&
        PostDraftValidator.submission(draft) != null
}

internal class PostDraftViewModel(
    private val writer: PostWriter,
    private val ownerId: String,
    private val photoStore: PhotoStore,
    private val context: Context,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val recordingDirectory = File(context.cacheDir, "market_recordings")
    private var draftRevision = savedState.get<Bundle>(DRAFT)?.getLong(REVISION) ?: 0L
    private val form = MutableStateFlow(
        PostFormState(draft = restoreDraft(), postedId = savedState.get<String>(POSTED_ID)),
    )
    val state = form.asStateFlow()
    private val notices = Channel<Int>(Channel.BUFFERED)
    val messages = notices.receiveAsFlow()
    private var finished = false
    private var sendingJob: Job? = null
    private val attempt = PostAttempt(
        begin = { writer.begin(ownerId) },
        restored = savedState.get<Bundle>(PENDING_POST)?.let { pending ->
            pending.getString(MEMORY_ID)?.let { PendingPost(it, pending.getLong(REVISION)) }
        },
        onPendingChanged = { pending ->
            savedState[PENDING_POST] = pending?.let {
                Bundle().apply {
                    putString(MEMORY_ID, it.id)
                    putLong(REVISION, it.draftRevision)
                }
            }
        },
    )
    private var recording: Recording? = null
    private var timer: Job? = null

    fun edit(field: PostField, value: String) = editDraft { it.edit(field, value) }
    fun editYear(value: String) = editDraft { it.editYear(value) }
    val tagLoader = TagLoader(writer, viewModelScope) { options ->
        // A restored draft may refer to a renamed or removed tag.
        editDraft { draft ->
            draft.copy(
                contentTag = options.contents.firstOrNull { it.id == draft.contentTag?.id },
                emotionTag = options.emotions.firstOrNull { it.id == draft.emotionTag?.id },
            )
        }
    }
    fun toggleContent(tag: TagOption) = editDraft { draft ->
        draft.copy(contentTag = tag.takeUnless { it.id == draft.contentTag?.id })
    }
    fun toggleEmotion(tag: TagOption) = editDraft { draft ->
        draft.copy(emotionTag = tag.takeUnless { it.id == draft.emotionTag?.id })
    }

    fun editPrice(value: String) = editDraft { it.copy(price = value) }
    fun setVisibility(visibility: PostVisibility) = editDraft { it.copy(visibility = visibility) }

    private fun editDraft(change: (ApiPostDraft) -> ApiPostDraft) {
        if (!finished && form.value.editable) {
            val previous = form.value.draft
            val updated = change(previous)
            if (updated == previous) return
            draftRevision++
            savedState[DRAFT] = Bundle().apply {
                putLong(REVISION, draftRevision)
                for ((field, value) in updated.fields) putString(field.name, value)
                putString("year", updated.year)
                putString("price", updated.price)
                putString("contentId", updated.contentTag?.id)
                putString("contentName", updated.contentTag?.name)
                putString("emotionId", updated.emotionTag?.id)
                putString("emotionName", updated.emotionTag?.name)
                putString("visibility", updated.visibility.name)
                putString("photo", updated.photo?.localFile?.name)
                putString("audio", updated.audio?.name)
            }
            form.update { it.copy(draft = updated, sendFailed = false) }
        }
    }

    private fun restoreDraft(): ApiPostDraft {
        val stored = savedState.get<Bundle>(DRAFT) ?: return ApiPostDraft()
        return ApiPostDraft(
            fields = PostField.entries.associateWith { stored.getString(it.name).orEmpty() },
            year = stored.getString("year").orEmpty(),
            price = stored.getString("price").orEmpty(),
            contentTag = stored.getString("contentId")?.let { TagOption(it, stored.getString("contentName").orEmpty()) },
            emotionTag = stored.getString("emotionId")?.let { TagOption(it, stored.getString("emotionName").orEmpty()) },
            visibility = PostVisibility.entries.firstOrNull { it.name == stored.getString("visibility") }
                ?: PostVisibility.PUBLIC,
            photo = stored.getString("photo")?.let {
                photoStore.restoreDraftPhoto(it, context.getString(R.string.post_photo_caption))
            },
            audio = stored.getString("audio")?.takeIf(RECORDING_NAME::matches)?.let {
                File(recordingDirectory, it).takeIf(File::isFile)
            },
        )
    }

    fun startCapture(launch: (Uri) -> Unit) {
        if (!canPickPhoto()) return
        try {
            val uri = photoStore.createCapture()
            savedState[PENDING_CAPTURE] = uri
            launch(uri)
        } catch (_: Exception) {
            savedState.remove<Uri>(PENDING_CAPTURE)?.let(photoStore::deleteCapture)
            notices.trySend(R.string.post_camera_error)
        }
    }

    fun startPicker(launch: () -> Unit) {
        if (!canPickPhoto()) return
        try {
            launch()
        } catch (_: RuntimeException) {
            notices.trySend(R.string.post_photo_error)
        }
    }

    private fun canPickPhoto() = !finished && form.value.editable && !form.value.processingPhoto &&
        savedState.get<Uri>(PENDING_CAPTURE) == null

    fun onCaptureResult(success: Boolean, caption: String) {
        val uri = savedState.remove<Uri>(PENDING_CAPTURE) ?: return
        if (success) importPhoto(uri, caption, capture = true) else photoStore.deleteCapture(uri)
    }

    fun onPickerResult(uri: Uri?, caption: String) {
        if (uri != null) importPhoto(uri, caption, capture = false)
    }

    private fun importPhoto(uri: Uri, caption: String, capture: Boolean) {
        if (!canPickPhoto()) {
            if (capture) photoStore.deleteCapture(uri)
            return
        }
        form.update { it.copy(processingPhoto = true) }
        viewModelScope.launch {
            var imported: MemoryPhoto? = null
            try {
                withContext(Dispatchers.IO) { imported = photoStore.importPhoto(uri, caption) }
                if (!finished) {
                    val old = form.value.draft.photo
                    editDraft { it.copy(photo = imported) }
                    imported = null
                    old?.localFile?.delete()
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                notices.trySend(R.string.post_photo_error)
            } finally {
                withContext(Dispatchers.IO + NonCancellable) {
                    imported?.localFile?.delete()
                    if (capture) photoStore.deleteCapture(uri)
                }
                form.update { it.copy(processingPhoto = false) }
            }
        }
    }

    fun removePhoto() {
        if (!canPickPhoto()) return
        form.value.draft.photo?.localFile?.delete()
        editDraft { it.copy(photo = null) }
    }

    fun denyMicrophone() {
        form.update { it.copy(microphoneDenied = true) }
    }

    @Suppress("DEPRECATION")
    fun startRecording() {
        if (finished || !form.value.editable || recording != null) return
        form.update { it.copy(microphoneDenied = false) }
        var file: File? = null
        var recorder: MediaRecorder? = null
        try {
            recordingDirectory.mkdirs()
            val output = File.createTempFile("recording-", ".m4a", recordingDirectory)
            file = output
            val media = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
            recorder = media
            media.setAudioSource(MediaRecorder.AudioSource.MIC)
            media.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            media.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            media.setOutputFile(output.absolutePath)
            media.setMaxDuration(MAX_RECORDING_SECONDS * 1000)
            media.setOnInfoListener { source, what, _ ->
                if (recording?.recorder === source && what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                    stopRecording()
                }
            }
            media.setOnErrorListener { source, _, _ ->
                if (recording?.recorder === source) stopRecording(keep = false)
            }
            media.prepare()
            media.start()
            recording = Recording(media, output, SystemClock.elapsedRealtime())
            form.value.draft.audio?.delete()
            editDraft { it.copy(audio = null) }
            form.update { it.copy(elapsedSeconds = 0) }
            timer = viewModelScope.launch {
                while (true) {
                    delay(200)
                    val active = recording ?: break
                    val elapsed = active.seconds
                    if (elapsed >= MAX_RECORDING_SECONDS) {
                        stopRecording()
                        break
                    }
                    form.update { it.copy(elapsedSeconds = elapsed) }
                }
            }
        } catch (_: Exception) {
            runCatching { recorder?.release() }
            file?.delete()
            notices.trySend(R.string.post_record_failed)
        }
    }

    fun stopRecording() = stopRecording(keep = true)

    private fun stopRecording(keep: Boolean) {
        val active = recording ?: return
        recording = null
        timer?.cancel()
        val duration = active.seconds
        try {
            active.recorder.stop()
        } catch (_: RuntimeException) {
            // The recorder can already be stopped when its duration limit is reached.
        } finally {
            runCatching { active.recorder.release() }
        }
        val durationMillis = if (keep && !finished) recordingDuration(active.file) else null
        if (durationMillis != null && durationMillis >= 1000) {
            editDraft { it.copy(audio = active.file) }
        } else {
            active.file.delete()
            if (!finished) {
                val tooShort = keep && (duration < 1 || durationMillis != null && durationMillis < 1000)
                notices.trySend(if (tooShort) R.string.post_record_too_short else R.string.post_record_failed)
            }
        }
        form.update { it.copy(elapsedSeconds = null) }
    }

    private fun recordingDuration(file: File): Long? = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } finally {
            runCatching { retriever.release() }
        }
    }.getOrNull()

    fun submit() {
        if (finished || !form.value.canSubmit) return
        val submission = PostDraftValidator.submission(form.value.draft) ?: return
        val photoAvailable = submission.photo.isFile
        val audioAvailable = submission.audio.isFile
        if (!photoAvailable || !audioAvailable) {
            editDraft {
                it.copy(photo = it.photo.takeIf { photoAvailable }, audio = it.audio.takeIf { audioAvailable })
            }
            notices.trySend(if (!photoAvailable) R.string.post_photo_error else R.string.api_audio_failed)
            return
        }
        val revision = draftRevision
        form.update { it.copy(sending = true, sendFailed = false) }
        sendingJob = viewModelScope.launch {
            try {
                val id = attempt.submit(submission, revision)
                finished = true
                val draft = form.value.draft
                draft.photo?.localFile?.delete()
                draft.audio?.delete()
                savedState.remove<Bundle>(DRAFT)
                savedState[POSTED_ID] = id
                form.update { it.copy(postedId = id) }
            } catch (cancelled: CancellationException) {
                if (!finished) form.update { it.copy(sendFailed = true) }
                throw cancelled
            } catch (_: Exception) {
                form.update { it.copy(sendFailed = true) }
            } finally {
                form.update { it.copy(sending = false) }
            }
        }
    }

    fun onStop() {
        stopRecording()
        sendingJob?.cancel()
    }

    fun discard() {
        if (finished) return
        finished = true
        stopRecording(keep = false)
        val job = sendingJob
        job?.cancel()
        savedState.remove<Uri>(PENDING_CAPTURE)?.let(photoStore::deleteCapture)
        savedState.remove<Bundle>(DRAFT)
        val draft = form.value.draft
        cleanupScope.launch {
            job?.join()
            draft.photo?.localFile?.delete()
            draft.audio?.delete()
            runCatching { attempt.discard() }
        }
    }

    override fun onCleared() = discard()

    private data class Recording(val recorder: MediaRecorder, val file: File, val started: Long) {
        val seconds get() = ((SystemClock.elapsedRealtime() - started) / 1000).toInt()
    }

    private companion object {
        const val PENDING_CAPTURE = "marketPendingCapture"
        const val DRAFT = "marketPostDraft"
        const val PENDING_POST = "marketPendingPost"
        const val POSTED_ID = "marketPostedId"
        const val MEMORY_ID = "memoryId"
        const val REVISION = "draftRevision"
        const val MAX_RECORDING_SECONDS = 60
        val RECORDING_NAME = Regex("recording-[A-Za-z0-9_-]+\\.m4a")
        val cleanupScope = CoroutineScope(Dispatchers.Main.immediate)
    }
}
