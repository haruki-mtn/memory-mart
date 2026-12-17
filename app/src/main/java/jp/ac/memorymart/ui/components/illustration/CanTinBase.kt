package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import jp.ac.memorymart.domain.model.PackageMotif

/**
 * 横長の缶詰（サバ缶）。正規化座標。底は y=0.90、中心は x=0.5。
 *
 * 他の棚の外形（バウンディングボックス）:
 * - お届け物の小包: 幅 0.68 × 高さ 0.68 = 面積 0.4624（x 0.16–0.84, y 0.18–0.86）
 * - ガラス瓶（王冠を含む）: 幅 0.34 × 高さ 0.70 = 面積 0.2380（x 0.33–0.67, y 0.20–0.90）
 * - ピローパウチ（側面の膨らみとシールの山を含む）: 幅 0.60 × 高さ 0.544 = 面積 0.3264
 *   （x 0.20–0.80, y 0.378–0.922）
 * - 3つの平均面積: 0.3423
 *
 * 缶: 幅 0.70（小包 0.68 の +2.9%。許容は ±5%）、高さ 0.4375（幅 / 1.6。幅:高さ = 1.60:1）。
 * 上端 y=0.4625、底 y=0.90。面積 0.3063 は平均の 89.5%（-10.5%。許容は ±15%）。
 * 目安の幅 0.60–0.64 では、小包の幅と面積の両方を同時に満たせないため、読み取り値を優先した。
 */
internal object CanTinSpec {
    const val centerX = 0.50f
    const val width = 0.70f
    const val heightRatio = 1.6f
    const val radiusY = 0.055f
    const val bottomY = 0.90f
    const val bandHeight = 0.036f
    const val ribRatio = 0.08f
    const val ribGap = 0.012f
    const val lineInset = 0.02f
    const val ringRadius = 0.046f
    const val ovalRx = 0.052f
    const val ovalRy = 0.0195f
    const val tabGap = 0.014f

    val height: Float get() = width / heightRatio
    val radiusX: Float get() = width / 2f
    val topY: Float get() = bottomY - height
    val topCenterY: Float get() = topY + radiusY
    val bottomCenterY: Float get() = bottomY - radiusY
    val bodyHeight: Float get() = bottomCenterY - topCenterY
    val upperRibY: Float get() = topCenterY + bodyHeight * ribRatio
    val lowerRibY: Float get() = bottomCenterY - bodyHeight * ribRatio
    val labelTop: Float get() = topCenterY + radiusY
    val labelBottom: Float get() = lowerRibY - ribGap
    val upperBandBottom: Float get() = labelTop + bandHeight
    val lowerBandTop: Float get() = labelBottom - bandHeight
    val lineLeft: Float get() = centerX - radiusX + lineInset
    val lineRight: Float get() = centerX + radiusX - lineInset
    val tabSpan: Float get() = ovalRx * 2f + tabGap + ringRadius * 2f
    val tabLeft: Float get() = centerX - tabSpan / 2f
    val ovalCenterX: Float get() = tabLeft + ovalRx
    val ringCenterX: Float get() = tabLeft + ovalRx * 2f + tabGap + ringRadius
}

/**
 * 図案は上下の帯のあいだの白い部分の中央。
 * 辺は変更前と同じ（枠幅の 0.198 = 以前の缶幅 0.36 の 55%）。95% 以上。
 * 枠の縦横比 3:4 では、この正方形の高さは白い部分（約 0.162）の約 91%。
 */
internal object CanTinMark {
    const val centerX = CanTinSpec.centerX
    val centerY: Float
        get() = (CanTinSpec.upperBandBottom + CanTinSpec.lowerBandTop) / 2f
    const val sideOverWidth = 0.36f * 0.55f
}

internal data class CanTinPaths(
    val body: Path,
    val lidRim: Path,
    val tab: Path,
)

internal fun canTinPaths(frame: Frame): CanTinPaths {
    val spec = CanTinSpec
    val ringCenter = frame.o(spec.ringCenterX, spec.topCenterY)
    val ring = frame.width * spec.ringRadius
    return CanTinPaths(
        body = frame.cylinderPath(
            centerX = spec.centerX,
            radiusX = spec.radiusX,
            radiusY = spec.radiusY,
            topCenterY = spec.topCenterY,
            bottomCenterY = spec.bottomCenterY,
        ),
        lidRim = frame.lidFrontRim(spec.centerX, spec.topCenterY, spec.radiusX, spec.radiusY),
        tab = Path().apply {
            addOval(Rect(ringCenter.x - ring, ringCenter.y - ring, ringCenter.x + ring, ringCenter.y + ring))
            addOval(frame.ellipseRect(spec.ovalCenterX, spec.topCenterY, spec.ovalRx, spec.ovalRy))
        },
    )
}

internal fun DrawScope.drawCanTinOutline(
    paths: CanTinPaths,
    color: Color,
    stroke: Stroke,
) {
    drawPath(paths.body, color, style = stroke)
    drawPath(paths.lidRim, color, style = stroke)
    drawPath(paths.tab, color, style = stroke)
}

internal fun DrawScope.drawCanTin(
    frame: Frame,
    paths: CanTinPaths,
    motif: PackageMotif,
    palette: IllustrationPalette,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val spec = CanTinSpec
    val hairline = hairlineStroke(stroke)
    // 奥: 胴、上下の帯、帯のあいだの白、蓋。手前: 輪郭、リブ、プルタブ、図案。
    drawPath(paths.body, palette.body)
    clipPath(paths.body) {
        drawBand(frame, spec.upperBandBottom, spec.lowerBandTop, palette.paper)
        drawBand(frame, spec.labelTop, spec.upperBandBottom, palette.band)
        drawBand(frame, spec.lowerBandTop, spec.labelBottom, palette.band)
    }
    val lid = frame.ellipseRect(spec.centerX, spec.topCenterY, spec.radiusX, spec.radiusY)
    drawOval(color = palette.paper, topLeft = lid.topLeft, size = lid.size)
    drawPath(paths.body, palette.line, style = stroke)
    drawPath(paths.lidRim, palette.line, style = stroke)
    drawLine(palette.line, frame.o(spec.lineLeft, spec.upperRibY), frame.o(spec.lineRight, spec.upperRibY), hairline.width, StrokeCap.Round)
    drawLine(palette.line, frame.o(spec.lineLeft, spec.upperBandBottom), frame.o(spec.lineRight, spec.upperBandBottom), hairline.width, StrokeCap.Round)
    drawLine(palette.line, frame.o(spec.lineLeft, spec.lowerBandTop), frame.o(spec.lineRight, spec.lowerBandTop), hairline.width, StrokeCap.Round)
    drawLine(palette.line, frame.o(spec.lineLeft, spec.lowerRibY), frame.o(spec.lineRight, spec.lowerRibY), hairline.width, StrokeCap.Round)
    drawPath(paths.tab, palette.line, style = hairline)
    drawMark(
        mark = motif,
        center = frame.o(CanTinMark.centerX, CanTinMark.centerY),
        side = frame.width * CanTinMark.sideOverWidth,
        showFineDetail = showFineDetail,
        color = palette.line,
        strokeWidth = motifStroke(stroke).width,
    )
}

private fun DrawScope.drawBand(frame: Frame, top: Float, bottom: Float, color: Color) {
    drawRect(
        color = color,
        topLeft = frame.o(0f, top),
        size = Size(frame.width, frame.y(bottom) - frame.y(top)),
    )
}
