package jp.ac.memorymart.ui.components.illustration

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.PackageShape
import jp.ac.memorymart.domain.model.PackageMotif

enum class IllustrationState {
    STOCKED,
    SOLD_OUT,
}

/**
 * 既定値は、枠全体を今までどおりの大きさで描く。
 * 棚カードだけ [viewportTop]〜[viewportBottom] を渡し、同じ縮尺のまま上の余白を切る。
 * [deliveryScale] はお届け物だけ、足元を支点に位置と長さを縮める。線の太さは縮尺前の枠から決める。
 * [showGuides] はプレビュー専用。本番の棚には渡さない。
 */
@Composable
fun PackageIllustration(
    packageShape: PackageShape,
    motif: PackageMotif?,
    state: IllustrationState,
    modifier: Modifier = Modifier,
    viewportTop: Float = 0f,
    viewportBottom: Float = 1f,
    deliveryScale: Float = 1f,
    deliveryPivotX: Float = 0.5f,
    deliveryPivotY: Float = IllustrationStyle.productFootY,
    showGuides: Boolean = false,
) {
    val description = stringResource(descriptionRes(packageShape, motif, state))
    val line = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.secondary
    val palette = IllustrationPalette(
        line = line.copy(alpha = IllustrationStyle.lineAlpha),
        soldOut = line.copy(alpha = IllustrationStyle.soldOutAlpha),
        liquid = accent.copy(alpha = IllustrationStyle.liquidAlpha),
        label = accent.copy(alpha = IllustrationStyle.labelAlpha),
        body = MaterialTheme.colorScheme.surfaceVariant,
        tape = line.copy(alpha = IllustrationStyle.tapeAlpha),
        paper = MaterialTheme.colorScheme.surface,
        shelf = MaterialTheme.colorScheme.outline,
        wrinkle = line.copy(alpha = IllustrationStyle.wrinkleAlpha),
        night = accent.copy(alpha = IllustrationStyle.nightAlpha),
        soft = accent.copy(alpha = IllustrationStyle.softAlpha),
        band = accent.copy(alpha = IllustrationStyle.bandAlpha),
        side = line.copy(alpha = IllustrationStyle.sideAlpha),
    )
    val guide = accent
    val crop = viewportTop != 0f || viewportBottom != 1f
    if (crop) {
        BoxWithConstraints(modifier) {
            val widthPx = constraints.maxWidth
            val windowModifier = if (widthPx == Constraints.Infinity) {
                Modifier.fillMaxWidth()
            } else {
                val height = with(LocalDensity.current) {
                    artWindowHeightPx(widthPx.toFloat(), viewportTop, viewportBottom).toDp()
                }
                Modifier
                    .fillMaxWidth()
                    .height(height)
            }
            IllustrationCanvas(
                description = description,
                palette = palette,
                guide = guide,
                packageShape = packageShape,
                motif = motif,
                state = state,
                crop = true,
                viewportTop = viewportTop,
                viewportBottom = viewportBottom,
                deliveryScale = deliveryScale,
                deliveryPivotX = deliveryPivotX,
                deliveryPivotY = deliveryPivotY,
                showGuides = showGuides,
                modifier = windowModifier,
            )
        }
    } else {
        IllustrationCanvas(
            description = description,
            palette = palette,
            guide = guide,
            packageShape = packageShape,
            motif = motif,
            state = state,
            crop = false,
            viewportTop = viewportTop,
            viewportBottom = viewportBottom,
            deliveryScale = deliveryScale,
            deliveryPivotX = deliveryPivotX,
            deliveryPivotY = deliveryPivotY,
            showGuides = showGuides,
            modifier = modifier,
        )
    }
}

@Composable
private fun IllustrationCanvas(
    description: String,
    palette: IllustrationPalette,
    guide: Color,
    packageShape: PackageShape,
    motif: PackageMotif?,
    state: IllustrationState,
    crop: Boolean,
    viewportTop: Float,
    viewportBottom: Float,
    deliveryScale: Float,
    deliveryPivotX: Float,
    deliveryPivotY: Float,
    showGuides: Boolean,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .semantics { contentDescription = description }
            .drawWithCache {
                val base = if (crop) {
                    val fullHeight = size.width / IllustrationStyle.uncroppedArtAspect
                    frameOf(Size(size.width, fullHeight))
                } else {
                    frameOf(size)
                }
                val delivery = if (deliveryScale == 1f) {
                    base
                } else {
                    base.scaledAbout(deliveryPivotX, deliveryPivotY, deliveryScale)
                }
                val showFineDetail = base.width >= IllustrationStyle.fineDetailMin.toPx()
                val strokeWidth = base.height * IllustrationStyle.strokeRatio
                val stockStroke = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                )
                val dashStroke = Stroke(
                    width = strokeWidth * 0.92f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(
                        intervals = floatArrayOf(strokeWidth * 1.5f, strokeWidth * 2.4f),
                        phase = 0f,
                    ),
                )
                val drink = if (packageShape == PackageShape.BOTTLE) orangeBottlePaths(base) else null
                val snack = if (packageShape == PackageShape.POUCH) snackPouchPaths(base) else null
                val can = if (packageShape == PackageShape.CAN) canTinPaths(base) else null
                val box = if (packageShape == PackageShape.BOX) deliveryBoxPath(delivery) else null
                val paint = fun DrawScope.() {
                    val soldOut = state == IllustrationState.SOLD_OUT
                    when (packageShape) {
                        PackageShape.BOTTLE -> if (soldOut) {
                            drawOrangeBottleOutline(drink!!, palette.soldOut, dashStroke)
                        } else if (motif != null) {
                            drawOrangeBottle(base, drink!!, motif, palette, stockStroke, showFineDetail)
                        }
                        PackageShape.POUCH -> if (!soldOut && motif != null) {
                            drawSnackPouch(base, snack!!, motif, palette, stockStroke, showFineDetail)
                        }
                        PackageShape.CAN -> if (soldOut) {
                            drawCanTinOutline(can!!, palette.soldOut, dashStroke)
                        } else if (motif != null) {
                            drawCanTin(base, can!!, motif, palette, stockStroke, showFineDetail)
                        }
                        PackageShape.BOX -> if (!soldOut && motif != null && box != null) {
                            drawDeliveryBox(delivery, box, motif, palette, stockStroke, showFineDetail)
                        }
                    }
                    drawShelfLine(base, palette.shelf, strokeWidth)
                    if (showGuides) {
                        drawViewportGuides(
                            frame = base,
                            marks = floatArrayOf(viewportTop, deliveryPivotY, viewportBottom),
                            color = guide,
                            strokeWidth = strokeWidth * 0.4f,
                        )
                    }
                }
                onDrawBehind {
                    if (crop) {
                        val originY = base.top + viewportTop * base.height
                        clipRect {
                            translate(top = -originY) { paint() }
                        }
                    } else {
                        paint()
                    }
                }
            },
    )
}

/** クロップ前の枠と同じ縮尺で、正規化 y の [viewportTop] から [viewportBottom] までの高さ。 */
internal fun artWindowHeightPx(widthPx: Float, viewportTop: Float, viewportBottom: Float): Float {
    if (widthPx <= 0f) return 0f
    val fullHeight = widthPx / IllustrationStyle.uncroppedArtAspect
    val frame = frameOf(Size(widthPx, fullHeight))
    val span = (viewportBottom - viewportTop).coerceAtLeast(0f)
    return span * frame.height
}

private fun DrawScope.drawViewportGuides(
    frame: Frame,
    marks: FloatArray,
    color: Color,
    strokeWidth: Float,
) {
    marks.forEach { mark ->
        val y = frame.y(mark)
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

private fun descriptionRes(
    packageShape: PackageShape,
    motif: PackageMotif?,
    state: IllustrationState,
): Int {
    if (state == IllustrationState.SOLD_OUT) {
        return when (packageShape) {
            PackageShape.BOTTLE -> R.string.illustration_drink_empty
            PackageShape.CAN -> R.string.illustration_can_empty
            PackageShape.POUCH -> R.string.illustration_snack
            PackageShape.BOX -> R.string.illustration_delivery
        }
    }
    return when (packageShape) {
        PackageShape.BOTTLE -> when (motif) {
            PackageMotif.ORANGE -> R.string.illustration_drink_orange
            PackageMotif.CRESCENT_STAR -> R.string.illustration_drink_crescent
            PackageMotif.UMBRELLA -> R.string.illustration_drink_umbrella
            PackageMotif.SNOWFLAKE -> R.string.illustration_drink_snow
            PackageMotif.FIREWORK -> R.string.illustration_drink_firework
            else -> R.string.illustration_drink
        }
        PackageShape.POUCH -> when (motif) {
            PackageMotif.TOAST -> R.string.illustration_snack_toast
            PackageMotif.BUNTING -> R.string.illustration_snack_bunting
            PackageMotif.BICYCLE -> R.string.illustration_snack_bicycle
            PackageMotif.TV -> R.string.illustration_snack_tv
            PackageMotif.BELL -> R.string.illustration_snack_bell
            else -> R.string.illustration_snack
        }
        PackageShape.CAN -> when (motif) {
            PackageMotif.SPEECH_BUBBLE_EMPTY -> R.string.illustration_can_bubble
            PackageMotif.POT -> R.string.illustration_can_pot
            PackageMotif.KEY -> R.string.illustration_can_key
            PackageMotif.MEDAL -> R.string.illustration_can_medal
            PackageMotif.WATCH -> R.string.illustration_can_watch
            else -> R.string.illustration_can
        }
        PackageShape.BOX -> when (motif) {
            PackageMotif.HEART -> R.string.illustration_delivery_heart
            PackageMotif.CAPSULE -> R.string.illustration_delivery_capsule
            else -> R.string.illustration_delivery
        }
    }
}
