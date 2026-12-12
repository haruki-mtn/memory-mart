package jp.ac.memorymart.ui.listingreceipt

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSupported
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.format.ListingReceipt
import jp.ac.memorymart.domain.format.ListingReceiptField
import jp.ac.memorymart.domain.format.QrMatrix
import jp.ac.memorymart.ui.components.DashedRule
import jp.ac.memorymart.ui.components.printer.PaperPrint
import jp.ac.memorymart.ui.components.printer.PrintAnimationSpec
import jp.ac.memorymart.ui.theme.LikeRed
import kotlin.math.roundToInt

private val PaperInset = 20.dp
private val ToothWidth = 8.dp
private val ToothDepth = 6.dp
private val PaperStroke = 1.dp
private val StoreHeaderGap = 24.dp
private val StoreBranchGap = 8.dp
private val StoreRuleInset = 12.dp
private val ReceiptTitleGap = 14.dp
private val StampSize = 72.dp
private val StampAddressOverlap = 6.dp
private val StampAboveRule = 4.dp
private val StampPaperEndInset = 8.dp
private val PaperFont = FontFamily.Monospace

@Composable
internal fun ListingReceiptPaper(
    slip: ListingReceipt,
    print: PaperPrint,
    code: QrMatrix?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .semantics { isTraversalGroup = true }
            .drawWithCache {
                val halfStroke = PaperStroke.toPx() / 2f
                val left = halfStroke
                val right = size.width - halfStroke
                val bottom = size.height - halfStroke
                val depth = ToothDepth.toPx()
                val topNotch = halfStroke + depth * print.value(PrintAnimationSpec::cut)
                val bottomNotch = bottom - depth
                val teeth = ((right - left) / ToothWidth.toPx()).roundToInt().coerceAtLeast(1)
                val step = (right - left) / teeth
                val paper = Path().apply {
                    moveTo(left, topNotch)
                    for (index in 0 until teeth) {
                        lineTo(left + (index + 0.5f) * step, halfStroke)
                        lineTo(left + (index + 1) * step, topNotch)
                    }
                    lineTo(right, bottomNotch)
                    for (index in teeth downTo 1) {
                        lineTo(left + (index - 0.5f) * step, bottom)
                        lineTo(left + (index - 1) * step, bottomNotch)
                    }
                    close()
                }
                onDrawBehind {
                    drawPath(paper, colors.surface)
                    drawPath(paper, colors.outline, style = Stroke(2 * halfStroke))
                }
            }
            .padding(
                start = PaperInset,
                end = PaperInset,
                top = StoreHeaderGap + ToothDepth + PaperStroke,
                bottom = PaperInset + ToothDepth,
            ),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Column {
            ListingReceiptHeading(slip.stampDate, print)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                slip.fields.forEach { ListingReceiptRow(it) }
            }
        }
        slip.quotedBody?.let {
            DashedRule(Modifier.fillMaxWidth())
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                PaperText(stringResource(R.string.listing_receipt_body_label), size = 12, muted = true)
                PaperText(it, size = 13)
            }
        }
        DashedRule(Modifier.fillMaxWidth())
        ListingReceiptFooter(slip.number, code)
    }
}

@Composable
private fun ListingReceiptHeading(date: String, print: PaperPrint) {
    var addressRight by remember { mutableFloatStateOf(0f) }
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                PaperText(stringResource(R.string.brand_name), size = 20, spacing = 1f, bold = true, align = TextAlign.Center)
                PaperText(stringResource(R.string.market_about_name), size = 13, align = TextAlign.Center)
                Spacer(Modifier.height(StoreBranchGap))
                PaperText(stringResource(R.string.listing_receipt_store_branch), size = 13, align = TextAlign.Center)
            }
            PaperText(
                stringResource(R.string.listing_receipt_store_address), size = 11,
                modifier = Modifier.fillMaxWidth(), muted = true, align = TextAlign.Center, maxLines = 2,
                onTextLayout = { addressRight = it.getLineRight(it.lineCount - 1) },
            )
            DashedRule(Modifier.fillMaxWidth().padding(vertical = StoreRuleInset))
            PaperText(
                stringResource(R.string.listing_receipt_title), size = 15,
                modifier = Modifier.fillMaxWidth().padding(bottom = ReceiptTitleGap), bold = true, align = TextAlign.Center,
            )
            AcceptanceStamp(date, print, Modifier)
        },
    ) { slots, constraints ->
        val content = constraints.copy(minHeight = 0)
        val store = slots[0].measure(content)
        val address = slots[1].measure(content)
        val rule = slots[2].measure(content)
        val title = slots[3].measure(content)
        val stamp = slots[4].measure(Constraints())
        val ruleTop = store.height + address.height
        val titleTop = ruleTop + rule.height
        val width = store.width
        val stampEnd = width + PaperInset.roundToPx() - StampPaperEndInset.roundToPx()
        layout(width, titleTop + title.height) {
            store.place(0, 0)
            address.place(0, store.height)
            rule.place(0, ruleTop)
            title.place(0, titleTop)
            val stampLeft = (addressRight - StampAddressOverlap.toPx()).roundToInt()
                .coerceAtMost(stampEnd - stamp.width)
            val stampTop = (ruleTop + (rule.height - stamp.height) / 2f - StampAboveRule.toPx()).roundToInt()
            stamp.place(stampLeft, stampTop)
        }
    }
}

@Composable
private fun ListingReceiptFooter(number: String, code: QrMatrix?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            PaperText(stringResource(R.string.listing_receipt_note_label), size = 10, muted = true)
            PaperText(stringResource(R.string.listing_receipt_note_view), size = 11, lineHeight = 16)
            PaperText(stringResource(R.string.listing_receipt_note_delete), size = 11, lineHeight = 16)
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            code?.let { ListingReceiptQr(it) }
            PaperText(number, size = 10, spacing = 2f, muted = true, align = TextAlign.Center)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            PaperText(stringResource(R.string.listing_receipt_thanks), size = 13, align = TextAlign.Center, bold = true)
            PaperText(
                stringResource(R.string.listing_receipt_thanks_english), size = 9, spacing = 1.2f,
                muted = true, align = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ListingReceiptRow(field: ListingReceiptField) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PaperText(field.label, size = 12, modifier = Modifier.weight(0.43f), muted = true)
        PaperText(
            text = field.value,
            size = 13,
            modifier = Modifier.weight(0.57f),
            align = TextAlign.End,
            maxLines = if (field.isTitle) 2 else Int.MAX_VALUE,
        )
    }
}

@Composable
private fun AcceptanceStamp(date: String, print: PaperPrint, modifier: Modifier) {
    Box(
        modifier.size(StampSize)
            .semantics(mergeDescendants = true) {}
            .graphicsLayer {
                val scale = print.value(PrintAnimationSpec::stampScale)
                scaleX = scale
                scaleY = scale
                rotationZ = PrintAnimationSpec.STAMP_TILT
                alpha = print.value(PrintAnimationSpec::stampAlpha)
                if (BlendMode.Multiply.isSupported()) blendMode = BlendMode.Multiply
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val outside = size.minDimension / 2f - 1.dp.toPx()
            drawCircle(LikeRed, radius = outside, style = Stroke(2.dp.toPx()))
            drawCircle(LikeRed, radius = outside - 4.dp.toPx(), style = Stroke(1.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PaperText(stringResource(R.string.listing_receipt_stamp), size = 18, bold = true, stamp = true)
            PaperText(date, size = 8, stamp = true)
        }
    }
}

@Composable
private fun PaperText(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    muted: Boolean = false,
    bold: Boolean = false,
    stamp: Boolean = false,
    spacing: Float = 0f,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    lineHeight: Int = size + 3,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = text,
        modifier = modifier,
        color = when {
            stamp -> LikeRed
            muted -> colors.onSurfaceVariant
            else -> colors.onSurface
        },
        fontFamily = PaperFont,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = spacing.sp,
        textAlign = align,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = onTextLayout,
    )
}


