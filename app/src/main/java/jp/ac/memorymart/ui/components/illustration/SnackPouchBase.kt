package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import jp.ac.memorymart.domain.model.PackageMotif
import kotlin.math.roundToInt

/**
 * スナックのピローパウチ。幅 0.56、高さ 0.50（y 0.40〜0.90）。
 * シールの山は幅 0.014 で 40 個。紙吹雪は描かない。
 */
internal object SnackPouchMark {
    const val centerX = 0.50f
    const val centerY = 0.65f
    const val badgeRadiusOverWidth = 0.16f
    const val sideOverWidth = badgeRadiusOverWidth * 2f * 0.70f
}

private const val BagLeft = 0.22f
private const val BagRight = 0.78f
private const val BagTop = 0.40f
private const val BagBottom = 0.90f
private const val SideBulge = 0.02f
private const val Pillow = 0.01f
private const val ToothWidth = 0.014f
private const val Peak = 0.012f
private const val Seal = 0.045f

internal data class SnackPouchPaths(
    val bag: Path,
    val sealTop: Path,
    val sealBottom: Path,
    val wrinkles: List<Path>,
    val sideWrinkles: List<Path>,
)

internal fun snackPouchPaths(frame: Frame): SnackPouchPaths {
    val teeth = ((BagRight - BagLeft) / ToothWidth).roundToInt()
    val bag = Path().apply {
        moveTo(frame.x(BagLeft), frame.y(edgeY(0f, top = true)))
        zigzag(frame, teeth, top = true, forward = true)
        val bulge = SideBulge / 0.75f
        cubicTo(
            frame.x(BagRight + bulge), frame.y(BagTop + (BagBottom - BagTop) / 3f),
            frame.x(BagRight + bulge), frame.y(BagTop + (BagBottom - BagTop) * 2f / 3f),
            frame.x(BagRight), frame.y(edgeY(1f, top = false)),
        )
        zigzag(frame, teeth, top = false, forward = false)
        cubicTo(
            frame.x(BagLeft - bulge), frame.y(BagTop + (BagBottom - BagTop) * 2f / 3f),
            frame.x(BagLeft - bulge), frame.y(BagTop + (BagBottom - BagTop) / 3f),
            frame.x(BagLeft), frame.y(edgeY(0f, top = true)),
        )
        close()
    }
    return SnackPouchPaths(
        bag = bag,
        sealTop = sealLine(frame, top = true),
        sealBottom = sealLine(frame, top = false),
        wrinkles = sealWrinkles(frame, top = true) + sealWrinkles(frame, top = false),
        sideWrinkles = sideWrinkles(frame),
    )
}

internal fun DrawScope.drawSnackPouch(
    frame: Frame,
    paths: SnackPouchPaths,
    motif: PackageMotif,
    palette: IllustrationPalette,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val hairline = hairlineStroke(stroke)
    val badge = frame.o(SnackPouchMark.centerX, SnackPouchMark.centerY)
    val badgeRadius = frame.width * SnackPouchMark.badgeRadiusOverWidth
    // 奥: 袋とバッジの塗り。手前: 輪郭、シール、しわ、図案。
    drawPath(paths.bag, palette.body)
    drawCircle(color = palette.label, radius = badgeRadius, center = badge)
    drawPath(paths.bag, palette.line, style = stroke)
    drawPath(paths.sealTop, palette.line, style = hairline)
    drawPath(paths.sealBottom, palette.line, style = hairline)
    paths.wrinkles.forEach { drawPath(it, palette.wrinkle, style = hairline) }
    if (showFineDetail) {
        paths.sideWrinkles.forEach { drawPath(it, palette.wrinkle, style = hairline) }
    }
    drawCircle(color = palette.line, radius = badgeRadius, center = badge, style = stroke)
    drawMark(
        mark = motif,
        center = badge,
        side = frame.width * SnackPouchMark.sideOverWidth,
        showFineDetail = showFineDetail,
        color = palette.line,
        strokeWidth = motifStroke(stroke).width,
    )
}

private fun edgeY(t: Float, top: Boolean): Float {
    val bow = 4f * Pillow * t * (1f - t)
    return if (top) BagTop - bow else BagBottom + bow
}

private fun Path.zigzag(frame: Frame, teeth: Int, top: Boolean, forward: Boolean) {
    for (i in 0 until teeth) {
        val startT = if (forward) i / teeth.toFloat() else 1f - i / teeth.toFloat()
        val endT = if (forward) (i + 1f) / teeth else 1f - (i + 1f) / teeth
        val midT = (startT + endT) / 2f
        val peakY = edgeY(midT, top) + if (top) -Peak else Peak
        lineTo(frame.x(xAt(midT)), frame.y(peakY))
        lineTo(frame.x(xAt(endT)), frame.y(edgeY(endT, top)))
    }
}

private fun sealLine(frame: Frame, top: Boolean): Path {
    val y0 = edgeY(0f, top) + if (top) Seal else -Seal
    val y1 = edgeY(1f, top) + if (top) Seal else -Seal
    val mid = edgeY(0.5f, top) + if (top) Seal else -Seal
    val control = 2f * mid - (y0 + y1) / 2f
    return Path().apply {
        moveTo(frame.x(BagLeft + 0.04f), frame.y(y0))
        quadraticTo(frame.x(0.50f), frame.y(control), frame.x(BagRight - 0.04f), frame.y(y1))
    }
}

private fun sealWrinkles(frame: Frame, top: Boolean): List<Path> {
    val spans = listOf(0.30f to 0.38f, 0.42f to 0.50f, 0.54f to 0.62f, 0.66f to 0.74f)
    return spans.map { (x0, x1) ->
        val t0 = tAt(x0)
        val t1 = tAt(x1)
        val tm = (t0 + t1) / 2f
        val inset = 0.018f
        val yBase0 = edgeY(t0, top) + if (top) Seal + inset else -(Seal + inset)
        val yBase1 = edgeY(t1, top) + if (top) Seal + inset else -(Seal + inset)
        val dip = if (top) 0.012f else -0.012f
        val yMid = edgeY(tm, top) + if (top) Seal + inset else -(Seal + inset) + dip
        Path().apply {
            moveTo(frame.x(x0), frame.y(yBase0))
            quadraticTo(frame.x((x0 + x1) / 2f), frame.y(yMid), frame.x(x1), frame.y(yBase1))
        }
    }
}

private fun sideWrinkles(frame: Frame): List<Path> {
    val spans = listOf(0.56f to 0.63f, 0.70f to 0.77f)
    val left = spans.map { (y0, y1) -> bow(frame, 0.275f, y0, y1, 0.014f) }
    val right = spans.map { (y0, y1) -> bow(frame, 0.725f, y0, y1, -0.014f) }
    return left + right
}

private fun bow(frame: Frame, x: Float, y0: Float, y1: Float, bend: Float): Path = Path().apply {
    moveTo(frame.x(x), frame.y(y0))
    quadraticTo(frame.x(x + bend), frame.y((y0 + y1) / 2f), frame.x(x), frame.y(y1))
}

private fun xAt(t: Float): Float = BagLeft + (BagRight - BagLeft) * t

private fun tAt(x: Float): Float = (x - BagLeft) / (BagRight - BagLeft)
