package jp.ac.memorymart.ui.listingreceipt

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.format.ListingReceipt
import jp.ac.memorymart.domain.format.ListingReceiptFormatter
import jp.ac.memorymart.domain.format.ListingReceiptText
import jp.ac.memorymart.domain.format.QrMatrix
import jp.ac.memorymart.domain.format.ReceiptCodePayload
import jp.ac.memorymart.domain.format.ZxingReceiptCodeEncoder
import jp.ac.memorymart.ui.components.printer.PaperPrint
import jp.ac.memorymart.ui.components.printer.PrintAnimationSpec
import jp.ac.memorymart.ui.components.printer.rememberPaperPrint
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.post.PostFormStyle
import jp.ac.memorymart.ui.shelf.titleRes
import kotlin.math.roundToInt

private val OutletHeight = 10.dp
private val PrintingCaptionGap = 12.dp
private val DetachedCaptionGap = 16.dp

@Composable
internal fun ListingReceiptScreen(
    post: MarketPost,
    onViewMemory: () -> Unit,
    onContinue: () -> Unit,
    onHome: () -> Unit,
    previewMillis: Int? = null,
) {
    val slip = rememberListingReceipt(post)
    val code = remember(slip.number) {
        try {
            ZxingReceiptCodeEncoder.encode(ReceiptCodePayload.build(slip.number))
        } catch (_: Exception) {
            null
        }
    }
    val print = rememberPaperPrint(previewMillis)
    val home = stringResource(R.string.post_back_home)
    BackHandler { if (print.isLive) print.skip() else onHome() }

    Scaffold(
        modifier = if (print.isLive) Modifier.pointerInput(print) {
            detectTapGestures { print.skip() }
        } else Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Box(Modifier.graphicsLayer { alpha = print.value(PrintAnimationSpec::appearance) }) {
                MarketPageBar(
                    title = stringResource(R.string.post_complete_title),
                    onBack = {
                        print.finish()
                        onHome()
                    },
                    backDescription = home,
                    centered = true,
                    navigationIcon = MarketIcon.CLOSE,
                )
            }
        },
        bottomBar = { ListingReceiptActions(print, home, onViewMemory, onContinue, onHome) },
    ) { padding ->
        ListingReceiptPrinter(slip, print, code, Modifier.padding(padding).fillMaxSize())
    }
}

@Composable
private fun ListingReceiptPrinter(
    slip: ListingReceipt,
    print: PaperPrint,
    code: QrMatrix?,
    modifier: Modifier,
) {
    val scroll = rememberScrollState()
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier) {
        val paperWidth = (maxWidth - 48.dp).coerceIn(0.dp, 320.dp)
        val outletWidth = paperWidth + 24.dp

        Column(
            Modifier.fillMaxSize().verticalScroll(scroll, enabled = print.ready),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ListingReceiptCaption(
                number = slip.number,
                print = print,
                bottomGap = DetachedCaptionGap,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .graphicsLayer { alpha = print.value(PrintAnimationSpec::appearance) },
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawWithContent {
                        val paperHeight = size.height.roundToInt()
                        val frame = print.frame(
                            paperHeight, OutletHeight.roundToPx(),
                            PrintingCaptionGap.roundToPx(), DetachedCaptionGap.roundToPx(),
                        )
                        if (frame.fedPixels > 0) {
                            clipRect(top = frame.clipTop.toFloat(), bottom = size.height + frame.clipTop) {
                                translate(top = frame.paperTop(paperHeight).toFloat()) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                        }
                        if (frame.outletHeight > 0) {
                            val height = frame.outletHeight.toFloat()
                            val width = outletWidth.roundToPx().coerceAtMost(size.width.roundToInt()).toFloat()
                            val left = ((size.width - width) / 2f).roundToInt().toFloat()
                            val top = frame.outletTop.toFloat()
                            val opacity = frame.outletAlpha * print.value(PrintAnimationSpec::appearance)
                            drawRoundRect(
                                colors.onSurface.copy(alpha = 0.82f),
                                topLeft = Offset(left, top),
                                size = Size(width, height),
                                cornerRadius = CornerRadius(height / 2f),
                                alpha = opacity,
                            )
                            clipRect(left = left, top = top, right = left + width, bottom = top + height) {
                                drawCircle(
                                    colors.secondary,
                                    radius = 2.5.dp.toPx(),
                                    center = Offset(left + width - 11.dp.toPx(), top + height / 2f),
                                    alpha = opacity * print.value(PrintAnimationSpec::led),
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.TopCenter,
            ) {
                val accessibility = if (print.ready) Modifier else Modifier.clearAndSetSemantics {}
                ListingReceiptPaper(slip, print, code, modifier = accessibility.width(paperWidth))
            }
            Box(
                Modifier
                    .padding(horizontal = PostFormStyle.edge, vertical = 20.dp)
                    .graphicsLayer { alpha = print.value(PrintAnimationSpec::actions) }
                    .then(if (print.ready) Modifier else Modifier.clearAndSetSemantics {}),
            ) {
                Text(
                    stringResource(R.string.post_complete_shelved),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ListingReceiptCaption(number: String, print: PaperPrint, bottomGap: Dp, modifier: Modifier) {
    val announcement = stringResource(R.string.post_complete_announce, number)
    val printing = stringResource(R.string.post_complete_printing)
    val received = stringResource(R.string.post_complete_received)
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    var announce by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        announce = true
    }
    Box(
        modifier.padding(horizontal = 12.dp).padding(bottom = bottomGap)
            .clearAndSetSemantics {
                liveRegion = LiveRegionMode.Polite
                if (announce) contentDescription = announcement
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            printing,
            Modifier.graphicsLayer { alpha = 1f - print.value(PrintAnimationSpec::caption) },
            color = color, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        Text(
            received,
            Modifier.graphicsLayer { alpha = print.value(PrintAnimationSpec::caption) },
            color = color, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ListingReceiptActions(
    print: PaperPrint,
    home: String,
    onView: () -> Unit,
    onContinue: () -> Unit,
    onHome: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val view = stringResource(R.string.post_view_memory)
    val next = stringResource(R.string.post_complete_continue)
    val enabled = print.ready
    Box(Modifier.fillMaxWidth().navigationBarsPadding()) {
        Column(
            Modifier.fillMaxWidth()
                .graphicsLayer {
                    val reveal = print.value(PrintAnimationSpec::actions)
                    alpha = reveal
                    translationY = PrintAnimationSpec.actionTravel.toPx() * (1f - reveal)
                }
                .then(if (enabled) Modifier else Modifier.clearAndSetSemantics {})
                .background(colors.surface),
        ) {
            HorizontalDivider(color = colors.outline)
            Column(
                Modifier.fillMaxWidth().padding(horizontal = PostFormStyle.edge, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Button(
                    onClick = onView,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth().height(52.dp).semantics { contentDescription = view },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary,
                        disabledContainerColor = colors.secondary,
                        disabledContentColor = colors.onSecondary,
                    ),
                ) { Text(view) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ListingReceiptSecondaryAction(next, enabled, onContinue, Modifier.weight(1f))
                    ListingReceiptSecondaryAction(home, enabled, onHome, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ListingReceiptSecondaryAction(label: String, enabled: Boolean, action: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.height(PostFormStyle.touch), contentAlignment = Alignment.Center) {
        OutlinedButton(
            onClick = action,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(PostFormStyle.touch).semantics { contentDescription = label },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = colors.onSurface,
                disabledContentColor = colors.onSurface,
            ),
            border = BorderStroke(1.dp, colors.outline),
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            Text(label, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun rememberListingReceipt(post: MarketPost): ListingReceipt {
    val year = stringResource(R.string.year_label).toIntOrNull() ?: ListingReceiptFormatter.DEFAULT_YEAR
    val text = ListingReceiptText(
        numberLabel = stringResource(R.string.listing_receipt_slip_label),
        dateLabel = stringResource(R.string.listing_receipt_date_label),
        itemLabel = stringResource(R.string.listing_receipt_item_label),
        shelfLabel = stringResource(R.string.listing_receipt_shelf_label),
        shelfName = post.remote?.let { remote ->
            remote.shelf?.let { stringResource(it.titleRes()) } ?: remote.categoryName
        } ?: stringResource(post.memory.category.titleRes()),
        sellerLabel = stringResource(R.string.listing_receipt_seller_label),
        fallbackSeller = stringResource(R.string.listing_receipt_seller_fallback),
        photoLabel = stringResource(R.string.listing_receipt_photo_label),
        photoCount = stringResource(R.string.listing_receipt_photo_count),
        priceLabel = stringResource(R.string.post_price),
        price = stringResource(R.string.price_zero),
        storeLabel = stringResource(R.string.listing_receipt_store_label),
        store = stringResource(R.string.brand_name),
        countLabel = stringResource(R.string.listing_receipt_count_label),
        count = stringResource(R.string.listing_receipt_count_value),
        volumeLabel = stringResource(R.string.listing_receipt_volume_label),
        bodyQuote = stringResource(R.string.listing_receipt_body_quoted),
    )
    return remember(post, year, text) { ListingReceiptFormatter.build(post, year, text) }
}

