package jp.ac.memorymart.ui.listingreceipt

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.ui.components.printer.PrintAnimationSpec
import jp.ac.memorymart.ui.preview.PreviewData
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Preview(showBackground = true, widthDp = 360, heightDp = 1200, name = "最終状態")
@Preview(showBackground = true, widthDp = 312, heightDp = 800, name = "紙幅264dp")
@Preview(showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f, name = "受付印・フォント1.3倍")
@Composable
private fun ReceiptFinished() = ReceiptPreview()

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "印字の途中")
@Composable
private fun ReceiptPrinting() = ReceiptPreview(
    millis = (PrintAnimationSpec.APPEAR_END_MS + PrintAnimationSpec.FEED_END_MS) / 2,
)

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "印字後・押印前")
@Composable
private fun ReceiptBeforeStamp() = ReceiptPreview(
    millis = (PrintAnimationSpec.FEED_END_MS + PrintAnimationSpec.STAMP_START_MS) / 2,
)

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "受付印の瞬間")
@Preview(showBackground = true, widthDp = 312, heightDp = 520, fontScale = 1.3f, name = "押印中・小さい画面")
@Composable
private fun ReceiptStamp() = ReceiptPreview(millis = PrintAnimationSpec.STAMP_CONTACT_MS)

@Preview(showBackground = true, widthDp = 360, heightDp = 1200, name = "題名が20字で折り返す")
@Composable
private fun ReceiptLongTitle() = ReceiptTitlePreview("祖母と歩いた帰り道に見た真冬の星空の記憶")

@Preview(showBackground = true, widthDp = 360, heightDp = 1200, name = "題名が短い")
@Composable
private fun ReceiptShortTitle() = ReceiptTitlePreview("星空")

@Composable
private fun ReceiptTitlePreview(title: String) {
    val post = receiptPost
    ReceiptPreview(post = post.copy(memory = post.memory.copy(title = title)))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "お届け物")
@Composable
private fun ReceiptDelivery() = ReceiptPreview(post = PreviewData.delivery.copy(seller = PreviewData.me))

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "写真なし")
@Composable
private fun ReceiptNoPhotos() = ReceiptPreview()

@Preview(showBackground = true, widthDp = 320, heightDp = 520, name = "小さな画面")
@Composable
private fun ReceiptSmall() = ReceiptPreview()

@Composable
private fun ReceiptPreview(
    post: MarketPost = receiptPost,
    millis: Int = PrintAnimationSpec.TOTAL_MS,
) {
    MemoryMartTheme {
        ListingReceiptScreen(
            post = post,
            onViewMemory = {},
            onContinue = {},
            onHome = {},
            previewMillis = millis,
        )
    }
}


private val receiptPost = PreviewData.drink.copy(seller = PreviewData.me)
