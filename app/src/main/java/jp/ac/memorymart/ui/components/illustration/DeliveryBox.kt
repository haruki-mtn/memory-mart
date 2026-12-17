package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import jp.ac.memorymart.domain.model.PackageMotif

internal fun deliveryBoxPath(frame: Frame): Path {
    val rect = Rect(frame.x(0.16f), frame.y(0.18f), frame.x(0.84f), frame.y(0.86f))
    val radius = frame.width * 0.03f
    return Path().apply {
        addRoundRect(RoundRect(rect, CornerRadius(radius, radius)))
    }
}

internal fun DrawScope.drawDeliveryBox(
    frame: Frame,
    outline: Path,
    motif: PackageMotif,
    palette: IllustrationPalette,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val box = Rect(frame.x(0.16f), frame.y(0.18f), frame.x(0.84f), frame.y(0.86f))
    drawPath(path = outline, color = palette.body)
    val tapeW = frame.width * 0.07f
    drawRect(
        color = palette.tape,
        topLeft = Offset(box.center.x - tapeW / 2f, box.top),
        size = Size(tapeW, box.height),
    )
    val tapeH = frame.height * 0.045f
    val tapeY = box.top + box.height * 0.14f
    drawRect(
        color = palette.tape,
        topLeft = Offset(box.left, tapeY),
        size = Size(box.width, tapeH),
    )
    drawPath(path = outline, color = palette.line, style = stroke)
    val slip = Rect(
        box.left + box.width * 0.46f,
        box.top + box.height * 0.52f,
        box.right - box.width * 0.08f,
        box.bottom - box.height * 0.08f,
    )
    drawRoundRect(
        color = palette.paper,
        topLeft = slip.topLeft,
        size = slip.size,
        cornerRadius = CornerRadius(frame.width * 0.015f, frame.width * 0.015f),
    )
    drawRoundRect(
        color = palette.line,
        topLeft = slip.topLeft,
        size = slip.size,
        cornerRadius = CornerRadius(frame.width * 0.015f, frame.width * 0.015f),
        style = Stroke(width = stroke.width * 0.75f, cap = StrokeCap.Round),
    )
    val lineW = stroke.width * 0.55f
    repeat(3) { index ->
        val y = slip.top + slip.height * (0.28f + index * 0.18f)
        drawLine(
            color = palette.line,
            start = Offset(slip.left + slip.width * 0.10f, y),
            end = Offset(slip.left + slip.width * 0.58f, y),
            strokeWidth = lineW,
            cap = StrokeCap.Round,
        )
    }
    val barLeft = slip.left + slip.width * 0.68f
    val barRight = slip.right - slip.width * 0.08f
    val bars = 6
    repeat(bars) { index ->
        val x = barLeft + (barRight - barLeft) * index / (bars - 1).toFloat()
        drawLine(
            color = palette.line,
            start = Offset(x, slip.top + slip.height * 0.22f),
            end = Offset(x, slip.bottom - slip.height * 0.18f),
            strokeWidth = if (index % 2 == 0) lineW * 1.3f else lineW * 0.7f,
            cap = StrokeCap.Round,
        )
    }
    val markBox = frame.square(0.64f, 0.46f, 0.15f)
    drawMark(
        mark = motif,
        center = markBox.center,
        side = markBox.width,
        showFineDetail = showFineDetail,
        color = palette.line,
        strokeWidth = motifStroke(stroke).width,
    )
}
