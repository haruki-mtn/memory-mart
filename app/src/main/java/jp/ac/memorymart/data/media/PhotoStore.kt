package jp.ac.memorymart.data.media

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.util.UUID
import jp.ac.memorymart.domain.model.MemoryPhoto

internal class PhotoStore(context: Context) {
    private val app = context.applicationContext
    private val captureDirectory = File(app.cacheDir, "market_capture")
    private val importsRoot = File(app.cacheDir, "market_imports")
    private val importsDirectory = File(importsRoot, sessionId)
    private val photoRoot = File(app.filesDir, "market_photos")
    private val photoDirectory = File(app.cacheDir, "market_draft_photos")

    fun createCapture(): Uri {
        val file = newFile(captureDirectory, ".jpg")
        return try {
            FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
        } catch (failure: RuntimeException) {
            file.delete()
            throw failure
        }
    }

    fun deleteCapture(uri: Uri) {
        val name = uri.lastPathSegment ?: return
        if (uri.authority == "${app.packageName}.fileprovider" && captureName.matches(name)) {
            File(captureDirectory, name).delete()
        }
    }

    fun importPhoto(uri: Uri, caption: String): MemoryPhoto {
        val source = newFile(importsDirectory, ".tmp")
        try {
            val input = app.contentResolver.openInputStream(uri) ?: throw IOException()
            input.use { read -> source.outputStream().use { write -> read.copyTo(write) } }
            val output = newFile(photoDirectory, ".jpg")
            var completed = false
            try {
                ImageProcessor.process(source, output)
                completed = true
                return MemoryPhoto(resName = "", caption = caption, localFile = output)
            } finally {
                if (!completed) output.delete()
            }
        } finally {
            source.delete()
        }
    }

    fun restoreDraftPhoto(name: String, caption: String): MemoryPhoto? {
        if (!captureName.matches(name)) return null
        val file = File(photoDirectory, name).takeIf { it.isFile } ?: return null
        return MemoryPhoto("", caption, file)
    }

    fun cleanPreviousSessions() {
        listOf(photoRoot, importsRoot).forEach { root ->
            root.listFiles()?.filter { it.name != sessionId }?.forEach { it.deleteRecursively() }
        }
        // Captures in cache remain available to an external camera across process recreation.
    }

    private fun newFile(directory: File, suffix: String): File {
        directory.mkdirs()
        return File(directory, UUID.randomUUID().toString() + suffix).also {
            if (!it.createNewFile()) throw IOException()
        }
    }

    private companion object {
        val sessionId: String = UUID.randomUUID().toString()
        val captureName = Regex("[0-9a-f-]{36}\\.jpg")
    }
}
