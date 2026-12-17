package jp.ac.memorymart.data.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/** Called on the I/O dispatcher. Only rendered pixels are written to the JPEG. */
internal object ImageProcessor {
    private const val MAX_EDGE = 1600
    private const val JPEG_QUALITY = 85

    fun process(source: File, destination: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(source.path, bounds)
        val longestEdge = maxOf(bounds.outWidth, bounds.outHeight)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException()
        var sample = 1
        while (longestEdge / (sample * 2) >= MAX_EDGE) sample *= 2

        val exif = if (ExifInterface.isSupportedMimeType(bounds.outMimeType.orEmpty())) {
            ExifInterface(source)
        } else {
            null
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = BitmapFactory.decodeFile(source.path, options) ?: throw IOException()
        try {
            val scale = (MAX_EDGE.toFloat() / maxOf(bitmap.width, bitmap.height)).coerceAtMost(1f)
            val rotation = exif?.rotationDegrees ?: 0
            val swapped = rotation == 90 || rotation == 270
            val width = ((if (swapped) bitmap.height else bitmap.width) * scale).roundToInt().coerceAtLeast(1)
            val height = ((if (swapped) bitmap.width else bitmap.height) * scale).roundToInt().coerceAtLeast(1)
            val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            try {
                val matrix = Matrix().apply {
                    postTranslate(-bitmap.width / 2f, -bitmap.height / 2f)
                    postScale(if (exif?.isFlipped == true) -scale else scale, scale)
                    postRotate(rotation.toFloat())
                    postTranslate(width / 2f, height / 2f)
                }
                Canvas(output).apply {
                    drawColor(Color.WHITE)
                    drawBitmap(bitmap, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
                }
                destination.outputStream().use { stream ->
                    if (!output.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)) throw IOException()
                }
            } finally {
                output.recycle()
            }
        } finally {
            bitmap.recycle()
        }
    }
}
