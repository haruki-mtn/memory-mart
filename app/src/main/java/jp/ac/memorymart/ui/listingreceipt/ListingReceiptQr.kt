package jp.ac.memorymart.ui.listingreceipt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.format.QrMatrix
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import kotlin.math.roundToInt

private val CodeSize = 120.dp
private const val QUIET_ZONE = 4

@Composable
internal fun ListingReceiptQr(matrix: QrMatrix) {
    val description = stringResource(R.string.listing_receipt_qr_description)
    val ink = MaterialTheme.colorScheme.onSurface
    val paper = MaterialTheme.colorScheme.surface
    Canvas(Modifier.size(CodeSize).semantics {
        role = Role.Image
        contentDescription = description
    }) {
        drawRect(paper)
        val width = size.width.roundToInt()
        val height = size.height.roundToInt()
        val paddedModules = matrix.size + 2 * QUIET_ZONE
        val modulePixels = minOf(width, height) / paddedModules
        if (modulePixels == 0) return@Canvas

        val paddedPixels = paddedModules * modulePixels
        val left = (width - paddedPixels) / 2 + QUIET_ZONE * modulePixels
        val top = (height - paddedPixels) / 2 + QUIET_ZONE * modulePixels
        val moduleSize = Size(modulePixels.toFloat(), modulePixels.toFloat())
        for (y in 0 until matrix.size) {
            for (x in 0 until matrix.size) {
                if (matrix[x, y]) {
                    drawRect(
                        ink,
                        topLeft = Offset((left + x * modulePixels).toFloat(), (top + y * modulePixels).toFloat()),
                        size = moduleSize,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "出品受付票のQRコード")
@Composable
private fun ListingReceiptQrPreview() {
    // Fixed "hello" test matrix from ZXing EncoderTestCase.testSimpleUTF8ECI.
    val rows = intArrayOf(
        0x1FC07F, 0x104541, 0x174A5D, 0x174D5D, 0x17555D, 0x104141, 0x1FD57F,
        0x001C00, 0x0678D0, 0x07062E, 0x0AEA0F, 0x1933D6, 0x017824, 0x001E71,
        0x1FDD64, 0x1044FD, 0x174860, 0x175D18, 0x175890, 0x104356, 0x1FCBB0,
    )
    val size = rows.size
    val modules = BooleanArray(size * size) { index ->
        (rows[index / size] and (1 shl (size - 1 - index % size))) != 0
    }
    MemoryMartTheme { ListingReceiptQr(QrMatrix(size, modules)) }
}
