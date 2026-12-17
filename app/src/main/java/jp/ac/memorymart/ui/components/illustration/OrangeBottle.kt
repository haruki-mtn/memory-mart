package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import jp.ac.memorymart.domain.model.PackageMotif

/** 王冠の上端。棚カードの表示範囲は、この値を基準にする。 */
internal const val OrangeCrownTop = 0.20f

/** オレンジの輪切りが占めていた正方形。中心 (0.50, 0.68)、一辺は枠幅の 0.17（半径 0.085 の2倍）。 */
internal object GlassBottleMark {
    const val centerX = 0.50f
    const val centerY = 0.68f
    const val sideOverWidth = 0.17f
}

internal data class OrangeBottlePaths(
    val glass: Path,
    val crown: Path,
    val label: Path,
)

internal fun orangeBottlePaths(frame: Frame): OrangeBottlePaths = OrangeBottlePaths(
    glass = orangeGlassPath(frame),
    crown = orangeCrownPath(frame),
    label = frame.roundRectPath(0.36f, 0.56f, 0.64f, 0.80f, radiusOverWidth = 0.02f),
)

private fun orangeCrownPath(frame: Frame): Path {
    val topY = OrangeCrownTop
    val baseY = 0.25f
    val peakY = 0.272f
    val topHalf = 0.062f
    val bottomHalf = 0.075f
    val leftTop = 0.5f - topHalf
    val rightTop = 0.5f + topHalf
    val leftBottom = 0.5f - bottomHalf
    val rightBottom = 0.5f + bottomHalf
    return Path().apply {
        moveTo(frame.x(leftTop), frame.y(topY))
        lineTo(frame.x(rightTop), frame.y(topY))
        lineTo(frame.x(rightBottom), frame.y(baseY))
        zigzagTo(frame, rightBottom, leftBottom, baseY, peakY, teeth = 5)
        close()
    }
}

private fun orangeGlassPath(frame: Frame): Path {
    val neckTopY = 0.25f
    val neckBottomY = 0.38f
    val bodyTopY = 0.47f
    val bottomY = 0.90f
    val neckTopHalf = 0.045f
    val neckBottomHalf = 0.055f
    val bodyHalf = 0.17f
    val cornerX = 0.04f
    val cornerY = cornerX * frame.width / frame.height
    val rightNeckTop = 0.5f + neckTopHalf
    val rightNeckBottom = 0.5f + neckBottomHalf
    val rightBody = 0.5f + bodyHalf
    val shoulderSpread = 0.012f
    val controlStartX = rightNeckBottom + shoulderSpread
    val controlStartY = neckBottomY + 0.025f
    val controlEndX = rightBody - 0.01f
    val controlEndY = bodyTopY - 0.025f
    fun mirror(x: Float) = 1f - x
    return Path().apply {
        moveTo(frame.x(mirror(rightNeckTop)), frame.y(neckTopY))
        lineTo(frame.x(mirror(rightNeckBottom)), frame.y(neckBottomY))
        cubicTo(
            frame.x(mirror(controlStartX)), frame.y(controlStartY),
            frame.x(mirror(controlEndX)), frame.y(controlEndY),
            frame.x(mirror(rightBody)), frame.y(bodyTopY),
        )
        lineTo(frame.x(mirror(rightBody)), frame.y(bottomY - cornerY))
        quadraticBezierTo(
            frame.x(mirror(rightBody)), frame.y(bottomY),
            frame.x(mirror(rightBody) + cornerX), frame.y(bottomY),
        )
        lineTo(frame.x(rightBody - cornerX), frame.y(bottomY))
        quadraticBezierTo(
            frame.x(rightBody), frame.y(bottomY),
            frame.x(rightBody), frame.y(bottomY - cornerY),
        )
        lineTo(frame.x(rightBody), frame.y(bodyTopY))
        cubicTo(
            frame.x(controlEndX), frame.y(controlEndY),
            frame.x(controlStartX), frame.y(controlStartY),
            frame.x(rightNeckBottom), frame.y(neckBottomY),
        )
        lineTo(frame.x(rightNeckTop), frame.y(neckTopY))
        close()
    }
}

internal fun DrawScope.drawOrangeBottleOutline(
    paths: OrangeBottlePaths,
    color: Color,
    stroke: Stroke,
) {
    drawPath(paths.glass, color, style = stroke)
    drawPath(paths.crown, color, style = stroke)
}

internal fun DrawScope.drawOrangeBottle(
    frame: Frame,
    paths: OrangeBottlePaths,
    motif: PackageMotif,
    palette: IllustrationPalette,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val hairline = hairlineStroke(stroke)
    // 奥: ガラスの塗り → 液体 → 気泡 → ラベル → 図案。手前: 輪郭、反射、王冠。
    drawPath(paths.glass, palette.body)
    val liquidTop = frame.y(0.42f)
    clipPath(paths.glass) {
        drawRect(
            color = palette.liquid,
            topLeft = Offset(frame.left, liquidTop),
            size = Size(frame.width, frame.bottom - liquidTop),
        )
        if (showFineDetail) {
            drawBubble(frame, 0.47f, 0.53f, 0.013f, palette.line, hairline)
            drawBubble(frame, 0.56f, 0.49f, 0.010f, palette.line, hairline)
            drawBubble(frame, 0.48f, 0.455f, 0.008f, palette.line, hairline)
        }
        drawLine(
            color = palette.line,
            start = frame.o(0.30f, 0.42f),
            end = frame.o(0.70f, 0.42f),
            strokeWidth = hairline.width,
            cap = StrokeCap.Round,
        )
    }
    drawPath(paths.label, palette.label)
    drawPath(paths.label, palette.line, style = hairline)
    drawMark(
        mark = motif,
        center = frame.o(GlassBottleMark.centerX, GlassBottleMark.centerY),
        side = frame.width * GlassBottleMark.sideOverWidth,
        showFineDetail = showFineDetail,
        color = palette.line,
        strokeWidth = motifStroke(stroke).width,
    )
    drawPath(paths.glass, palette.line, style = stroke)
    drawLine(
        color = palette.line,
        start = frame.o(0.38f, 0.50f),
        end = frame.o(0.38f, 0.62f),
        strokeWidth = hairline.width,
        cap = StrokeCap.Round,
    )
    drawPath(paths.crown, palette.body)
    drawPath(paths.crown, palette.line, style = stroke)
}

private fun DrawScope.drawBubble(
    frame: Frame,
    cx: Float,
    cy: Float,
    radiusOverWidth: Float,
    color: Color,
    stroke: Stroke,
) {
    drawOval(
        color = color,
        topLeft = frame.circleRect(cx, cy, radiusOverWidth).topLeft,
        size = frame.circleRect(cx, cy, radiusOverWidth).size,
        style = stroke,
    )
}

