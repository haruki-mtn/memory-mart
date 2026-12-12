package jp.ac.memorymart.domain.format

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

internal class QrMatrix(val size: Int, private val modules: BooleanArray) {
    operator fun get(x: Int, y: Int): Boolean = modules[y * size + x]
}

internal interface ReceiptCodeEncoder {
    fun encode(payload: String): QrMatrix
}

internal object ZxingReceiptCodeEncoder : ReceiptCodeEncoder {
    private val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
        EncodeHintType.MARGIN to 0,
    )

    override fun encode(payload: String): QrMatrix {
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 0, 0, hints)
        val size = matrix.width
        return QrMatrix(size, BooleanArray(size * size) { matrix[it % size, it / size] })
    }
}
