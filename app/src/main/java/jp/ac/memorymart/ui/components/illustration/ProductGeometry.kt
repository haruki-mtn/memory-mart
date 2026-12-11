package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.sin

internal fun Frame.ellipseRect(cx: Float, cy: Float, rx: Float, ry: Float): Rect =
    Rect(x(cx - rx), y(cy - ry), x(cx + rx), y(cy + ry))

internal fun Frame.circleRect(cx: Float, cy: Float, radiusOverWidth: Float): Rect {
    val radius = width * radiusOverWidth
    val center = o(cx, cy)
    return Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius)
}

internal fun circlePath(center: Offset, radius: Float): Path = Path().apply {
    addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
}

/**
 * 円筒の外形。上面は上半分の弧、底は下半分の弧。
 * [pinch] が正のとき、上端と下端の側面をその分だけ内側へ窄める。
 */
internal fun Frame.cylinderPath(
    centerX: Float,
    radiusX: Float,
    radiusY: Float,
    topCenterY: Float,
    bottomCenterY: Float,
    pinch: Float = 0f,
): Path {
    val left = centerX - radiusX
    val right = centerX + radiusX
    val topOval = ellipseRect(centerX, topCenterY, radiusX, radiusY)
    val bottomOval = ellipseRect(centerX, bottomCenterY, radiusX, radiusY)
    val neck = 0.07f
    return Path().apply {
        // 0° は右、正の回転は時計回り。180° から +180° で上面を左から右へ渡る。
        arcTo(topOval, startAngleDegrees = 180f, sweepAngleDegrees = 180f, forceMoveTo = true)
        if (pinch <= 0f) {
            lineTo(x(right), y(bottomCenterY))
        } else {
            val inner = right - pinch
            quadraticBezierTo(
                x(inner), y(topCenterY + neck * 0.5f),
                x(right), y(topCenterY + neck),
            )
            lineTo(x(right), y(bottomCenterY - neck))
            quadraticBezierTo(
                x(inner), y(bottomCenterY - neck * 0.5f),
                x(right), y(bottomCenterY),
            )
        }
        arcTo(bottomOval, startAngleDegrees = 0f, sweepAngleDegrees = 180f, forceMoveTo = false)
        if (pinch <= 0f) {
            lineTo(x(left), y(topCenterY))
        } else {
            val inner = left + pinch
            quadraticBezierTo(
                x(inner), y(bottomCenterY - neck * 0.5f),
                x(left), y(bottomCenterY - neck),
            )
            lineTo(x(left), y(topCenterY + neck))
            quadraticBezierTo(
                x(inner), y(topCenterY + neck * 0.5f),
                x(left), y(topCenterY),
            )
        }
        close()
    }
}

/** 上面楕円の手前側（下半分）。外形パスには含めず、線だけで描く。 */
internal fun Frame.lidFrontRim(
    centerX: Float,
    topCenterY: Float,
    radiusX: Float,
    radiusY: Float,
): Path = Path().apply {
    arcTo(
        rect = ellipseRect(centerX, topCenterY, radiusX, radiusY),
        startAngleDegrees = 0f,
        sweepAngleDegrees = 180f,
        forceMoveTo = true,
    )
}

internal fun Frame.roundRectPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radiusOverWidth: Float,
): Path = Path().apply {
    val radius = width * radiusOverWidth
    addRoundRect(
        RoundRect(
            rect = Rect(x(left), y(top), x(right), y(bottom)),
            cornerRadius = CornerRadius(radius, radius),
        ),
    )
}

internal fun Frame.polygonPath(points: List<Pair<Float, Float>>): Path = Path().apply {
    points.forEachIndexed { index, point ->
        val px = x(point.first)
        val py = y(point.second)
        if (index == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

/** 現在位置は (fromX, baseY)。山を [teeth] 個並べて (toX, baseY) まで進む。 */
internal fun Path.zigzagTo(
    frame: Frame,
    fromX: Float,
    toX: Float,
    baseY: Float,
    peakY: Float,
    teeth: Int,
) {
    val step = (toX - fromX) / teeth.toFloat()
    for (i in 0 until teeth) {
        val mid = fromX + step * (i + 0.5f)
        val end = fromX + step * (i + 1f)
        lineTo(frame.x(mid), frame.y(peakY))
        lineTo(frame.x(end), frame.y(baseY))
    }
}

/** 下から上へ立ち上る波。上にいくほど振れ幅だけを小さくする。 */
internal fun Frame.risingWave(
    x: Float,
    yTop: Float,
    yBottom: Float,
    amplitude: Float,
): Path {
    val steps = 16
    return Path().apply {
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val y = yBottom + (yTop - yBottom) * t
            val envelope = 1f - t * 0.65f
            val dx = amplitude * envelope * sin(t * PI * 2.0 * 1.25).toFloat()
            val px = this@risingWave.x(x + dx)
            val py = this@risingWave.y(y)
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
    }
}
