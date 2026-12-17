package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import jp.ac.memorymart.domain.model.PackageMotif
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * ラベルの図案。原点は正方形の左上、一辺は 1。
 * 線の太さは、ガラス瓶のオレンジの輪切り（motifStroke）に揃える。
 */
internal fun DrawScope.drawMark(
    mark: PackageMotif,
    center: Offset,
    side: Float,
    showFineDetail: Boolean,
    color: Color,
    strokeWidth: Float,
) {
    if (side <= 0f) return
    val space = MarkSpace(center, side)
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (mark) {
        PackageMotif.ORANGE -> drawOrange(space, color, stroke)
        PackageMotif.CRESCENT_STAR -> drawCrescentStar(space, color, stroke)
        PackageMotif.UMBRELLA -> drawUmbrella(space, color, stroke)
        PackageMotif.TOAST -> drawToast(space, color, stroke, showFineDetail)
        PackageMotif.BUNTING -> drawBunting(space, color, stroke)
        PackageMotif.SPEECH_BUBBLE_EMPTY -> drawEmptyBubble(space, color, strokeWidth)
        PackageMotif.POT -> drawPot(space, color, stroke, showFineDetail)
        PackageMotif.KEY -> drawKey(space, color, stroke)
        PackageMotif.HOURGLASS -> drawHourglass(space, color, stroke)
        PackageMotif.ENVELOPE -> drawEnvelope(space, color, stroke)
        PackageMotif.SPROUT -> drawSprout(space, color, stroke)
        PackageMotif.SNOWFLAKE -> drawSnowflake(space, color, stroke, showFineDetail)
        PackageMotif.FIREWORK -> drawFirework(space, color, stroke, showFineDetail)
        PackageMotif.BICYCLE -> drawBicycle(space, color, stroke)
        PackageMotif.TV -> drawTelevision(space, color, stroke, showFineDetail)
        PackageMotif.BELL -> drawBell(space, color, stroke, showFineDetail)
        PackageMotif.MEDAL -> drawMedal(space, color, stroke, showFineDetail)
        PackageMotif.WATCH -> drawWatch(space, color, stroke, showFineDetail)
        PackageMotif.HEART -> drawHeart(space, color, stroke)
        PackageMotif.CAPSULE -> drawCapsule(space, color, stroke, showFineDetail)
    }
}

private class MarkSpace(val center: Offset, val side: Float) {
    fun p(nx: Float, ny: Float): Offset = Offset(
        center.x + (nx - 0.5f) * side,
        center.y + (ny - 0.5f) * side,
    )

    fun s(n: Float): Float = n * side
}

/**
 * 旧 drawOrangeSlice と同じ円。
 * 外円半径 = side / 2。side を枠幅の 0.17 にすると、半径は枠幅の 0.085。
 */
private fun DrawScope.drawOrange(space: MarkSpace, color: Color, stroke: Stroke) {
    val center = space.p(0.5f, 0.5f)
    val radius = space.side * 0.5f
    drawCircle(color = color, radius = radius, center = center, style = stroke)
    drawCircle(color = color, radius = radius * 0.16f, center = center, style = stroke)
    val inner = radius * 0.22f
    val outer = radius * 0.90f
    repeat(8) { index ->
        val angle = Math.toRadians(index * 45.0 - 90.0)
        val cos = cos(angle).toFloat()
        val sin = sin(angle).toFloat()
        drawLine(
            color = color,
            start = Offset(center.x + cos * inner, center.y + sin * inner),
            end = Offset(center.x + cos * outer, center.y + sin * outer),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawCrescentStar(space: MarkSpace, color: Color, stroke: Stroke) {
    val outer = space.p(0.42f, 0.56f)
    val inner = space.p(0.58f, 0.56f)
    drawPath(
        crescentPath(outer, space.s(0.30f), inner, space.s(0.26f)),
        color,
        style = stroke,
    )
    val star = space.p(0.80f, 0.22f)
    val arm = space.s(0.065f)
    drawLine(color, Offset(star.x, star.y - arm), Offset(star.x, star.y + arm), stroke.width, StrokeCap.Round)
    drawLine(color, Offset(star.x - arm, star.y), Offset(star.x + arm, star.y), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawUmbrella(space: MarkSpace, color: Color, stroke: Stroke) {
    val left = 0.20f
    val right = 0.80f
    val rim = 0.52f
    val radius = (right - left) / 2f
    val canopy = Path().apply {
        moveTo(space.p(left, rim).x, space.p(left, rim).y)
        arcTo(
            rect = Rect(space.p(left, rim - radius), space.p(right, rim + radius)),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false,
        )
        val seg = (right - left) / 3f
        var x = right
        repeat(3) {
            val next = x - seg
            quadraticTo(
                space.p((x + next) / 2f, rim + 0.09f).x,
                space.p((x + next) / 2f, rim + 0.09f).y,
                space.p(next, rim).x,
                space.p(next, rim).y,
            )
            x = next
        }
        close()
    }
    drawPath(canopy, color, style = stroke)
    val hub = space.p(0.50f, rim + 0.045f)
    val tip = space.p(0.50f, 0.84f)
    drawLine(color, hub, tip, stroke.width, StrokeCap.Round)
    val hook = space.s(0.055f)
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = -90f,
        useCenter = false,
        topLeft = Offset(tip.x, tip.y - hook),
        size = Size(hook * 2f, hook * 2f),
        style = stroke,
    )
    drawLine(color, space.p(0.18f, 0.08f), space.p(0.28f, 0.17f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.42f, 0.05f), space.p(0.52f, 0.14f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.64f, 0.09f), space.p(0.74f, 0.18f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawToast(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    drawPath(breadPath(space, inset = 0f), color, style = stroke)
    if (showFineDetail) {
        drawPath(breadPath(space, inset = 0.07f), color, style = stroke)
    }
}

private fun breadPath(space: MarkSpace, inset: Float): Path {
    val left = 0.20f + inset
    val right = 0.80f - inset
    val shoulder = 0.42f + inset * 0.55f
    val bottom = 0.84f - inset
    val rise = (0.22f - inset * 0.35f).coerceAtLeast(0.08f)
    val corner = 0.08f
    return Path().apply {
        moveTo(space.p(left, shoulder).x, space.p(left, shoulder).y)
        lineTo(space.p(left, bottom - corner).x, space.p(left, bottom - corner).y)
        quadraticTo(
            space.p(left, bottom).x,
            space.p(left, bottom).y,
            space.p(left + corner, bottom).x,
            space.p(left + corner, bottom).y,
        )
        lineTo(space.p(right - corner, bottom).x, space.p(right - corner, bottom).y)
        quadraticTo(
            space.p(right, bottom).x,
            space.p(right, bottom).y,
            space.p(right, bottom - corner).x,
            space.p(right, bottom - corner).y,
        )
        lineTo(space.p(right, shoulder).x, space.p(right, shoulder).y)
        arcTo(
            rect = Rect(space.p(left, shoulder - rise), space.p(right, shoulder + rise)),
            startAngleDegrees = 0f,
            sweepAngleDegrees = -180f,
            forceMoveTo = false,
        )
        close()
    }
}

private fun DrawScope.drawBunting(space: MarkSpace, color: Color, stroke: Stroke) {
    val start = space.p(0.08f, 0.34f)
    val control = space.p(0.50f, 0.54f)
    val end = space.p(0.92f, 0.34f)
    val string = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(control.x, control.y, end.x, end.y)
    }
    drawPath(string, color, style = stroke)
    val knot = space.s(0.028f)
    drawCircle(color, knot, start, style = stroke)
    drawCircle(color, knot, end, style = stroke)
    val flags = 5
    for (index in 0 until flags) {
        val t = (index + 1f) / (flags + 1f)
        val at = quad(start, control, end, t)
        val half = space.s(0.065f)
        val drop = space.s(0.15f)
        val tip = Offset(at.x, at.y + drop)
        drawLine(color, Offset(at.x - half, at.y), tip, stroke.width, StrokeCap.Round)
        drawLine(color, tip, Offset(at.x + half, at.y), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(at.x + half, at.y), Offset(at.x - half, at.y), stroke.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawEmptyBubble(space: MarkSpace, color: Color, strokeWidth: Float) {
    val dash = space.s(0.055f)
    val stroke = Stroke(
        width = strokeWidth,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
    )
    val bubble = Rect(space.p(0.12f, 0.08f), space.p(0.88f, 0.68f))
    val corner = space.s(0.10f)
    drawRoundRect(
        color = color,
        topLeft = bubble.topLeft,
        size = bubble.size,
        cornerRadius = CornerRadius(corner, corner),
        style = stroke,
    )
    val tailLeft = space.p(0.28f, 0.68f)
    val tip = space.p(0.18f, 0.92f)
    val tailRight = space.p(0.46f, 0.68f)
    drawLine(color, tailLeft, tip, strokeWidth, StrokeCap.Round, pathEffect = stroke.pathEffect)
    drawLine(color, tip, tailRight, strokeWidth, StrokeCap.Round, pathEffect = stroke.pathEffect)
}

private fun DrawScope.drawPot(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val rim = 0.54f
    val rise = 0.10f
    val topL = 0.18f
    val topR = 0.82f
    val pot = Path().apply {
        moveTo(space.p(topL, rim).x, space.p(topL, rim).y)
        lineTo(space.p(0.30f, 0.86f).x, space.p(0.30f, 0.86f).y)
        lineTo(space.p(0.70f, 0.86f).x, space.p(0.70f, 0.86f).y)
        lineTo(space.p(topR, rim).x, space.p(topR, rim).y)
        arcTo(
            rect = Rect(space.p(topL, rim - rise), space.p(topR, rim + rise)),
            startAngleDegrees = 0f,
            sweepAngleDegrees = -180f,
            forceMoveTo = false,
        )
        close()
    }
    drawPath(pot, color, style = stroke)
    val knob = space.p(0.50f, rim - rise - 0.015f)
    drawCircle(color, space.s(0.030f), knob, style = stroke)
    if (showFineDetail) {
        drawPath(steamPath(space, 0.38f), color, style = stroke)
        drawPath(steamPath(space, 0.62f), color, style = stroke)
    } else {
        drawPath(steamPath(space, 0.50f), color, style = stroke)
    }
}

private fun steamPath(space: MarkSpace, x: Float): Path {
    val steps = 14
    val yTop = 0.08f
    val yBottom = 0.36f
    val amplitude = 0.035f
    return Path().apply {
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val y = yBottom + (yTop - yBottom) * t
            val envelope = 1f - t * 0.6f
            val dx = amplitude * envelope * sin(t * PI * 2.0).toFloat()
            val point = space.p(x + dx, y)
            if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
    }
}

private fun DrawScope.drawKey(space: MarkSpace, color: Color, stroke: Stroke) {
    val bow = space.p(0.34f, 0.46f)
    val radius = space.s(0.15f)
    drawCircle(color, radius, bow, style = stroke)
    drawCircle(color, radius * 0.42f, bow, style = stroke)
    val shaftEnd = space.p(0.84f, 0.46f)
    drawLine(color, Offset(bow.x + radius, bow.y), shaftEnd, stroke.width, StrokeCap.Round)
    val drop = space.s(0.18f)
    drawLine(color, shaftEnd, Offset(shaftEnd.x, shaftEnd.y + drop), stroke.width, StrokeCap.Round)
    val innerTooth = Offset(shaftEnd.x - space.s(0.12f), bow.y)
    drawLine(color, innerTooth, Offset(innerTooth.x, innerTooth.y + drop * 0.72f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawSnowflake(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val center = space.p(0.50f, 0.50f)
    val arm = space.s(0.40f)
    repeat(3) { index ->
        val angle = Math.toRadians(index * 60.0 - 90.0)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        drawLine(
            color,
            Offset(center.x - dx * arm, center.y - dy * arm),
            Offset(center.x + dx * arm, center.y + dy * arm),
            stroke.width,
            StrokeCap.Round,
        )
    }
    if (!showFineDetail) return
    val twig = space.s(0.07f)
    repeat(6) { index ->
        val angle = Math.toRadians(index * 60.0 - 90.0)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        listOf(0.55f, 0.78f).forEach { along ->
            val at = Offset(center.x + dx * arm * along, center.y + dy * arm * along)
            listOf(40.0, -40.0).forEach { spread ->
                val back = angle + Math.toRadians(180.0 + spread)
                drawLine(
                    color,
                    at,
                    Offset(
                        at.x + cos(back).toFloat() * twig,
                        at.y + sin(back).toFloat() * twig,
                    ),
                    stroke.width,
                    StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawFirework(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val center = space.p(0.50f, 0.50f)
    val gap = space.s(0.07f)
    repeat(8) { index ->
        val angle = Math.toRadians(index * 45.0 - 90.0)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        val length = if (index % 2 == 0) space.s(0.40f) else space.s(0.26f)
        val end = Offset(center.x + dx * length, center.y + dy * length)
        drawLine(
            color,
            Offset(center.x + dx * gap, center.y + dy * gap),
            end,
            stroke.width,
            StrokeCap.Round,
        )
        if (showFineDetail) {
            drawCircle(color = color, radius = space.s(0.018f), center = end, style = stroke)
        }
    }
}

private fun DrawScope.drawBicycle(space: MarkSpace, color: Color, stroke: Stroke) {
    val rear = space.p(0.28f, 0.70f)
    val front = space.p(0.74f, 0.70f)
    val radius = space.s(0.14f)
    drawCircle(color = color, radius = radius, center = rear, style = stroke)
    drawCircle(color = color, radius = radius, center = front, style = stroke)
    val seat = space.p(0.46f, 0.40f)
    drawPath(
        Path().apply {
            moveTo(rear.x, rear.y)
            lineTo(seat.x, seat.y)
            lineTo(front.x, front.y)
            close()
        },
        color,
        style = stroke,
    )
    drawLine(color, space.p(0.36f, 0.34f), space.p(0.54f, 0.34f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.56f, 0.50f), space.p(0.76f, 0.36f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawTelevision(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val screen = Rect(space.p(0.18f, 0.28f), space.p(0.82f, 0.72f))
    val corner = space.s(0.06f)
    drawRoundRect(
        color = color,
        topLeft = screen.topLeft,
        size = screen.size,
        cornerRadius = CornerRadius(corner, corner),
        style = stroke,
    )
    if (showFineDetail) {
        val inner = Rect(space.p(0.26f, 0.36f), space.p(0.74f, 0.64f))
        drawRoundRect(
            color = color,
            topLeft = inner.topLeft,
            size = inner.size,
            cornerRadius = CornerRadius(space.s(0.04f), space.s(0.04f)),
            style = stroke,
        )
    }
    drawLine(color, space.p(0.40f, 0.28f), space.p(0.30f, 0.12f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.60f, 0.28f), space.p(0.70f, 0.12f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.34f, 0.72f), space.p(0.34f, 0.84f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.66f, 0.72f), space.p(0.66f, 0.84f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawBell(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val body = Path().apply {
        val leftFoot = space.p(0.24f, 0.72f)
        val leftShoulder = space.p(0.32f, 0.48f)
        moveTo(leftFoot.x, leftFoot.y)
        lineTo(leftShoulder.x, leftShoulder.y)
        arcTo(
            rect = Rect(space.p(0.32f, 0.30f), space.p(0.68f, 0.66f)),
            startAngleDegrees = 180f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false,
        )
        val rightFoot = space.p(0.76f, 0.72f)
        lineTo(rightFoot.x, rightFoot.y)
        close()
    }
    drawPath(body, color, style = stroke)
    val crown = space.p(0.50f, 0.30f)
    val stemTop = space.p(0.50f, 0.22f)
    drawLine(color, crown, stemTop, stroke.width, StrokeCap.Round)
    val handle = space.s(0.045f)
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(stemTop.x - handle, stemTop.y - handle),
        size = Size(handle * 2f, handle * 2f),
        style = stroke,
    )
    val bob = space.p(0.50f, 0.84f)
    drawLine(color, space.p(0.50f, 0.72f), bob, stroke.width, StrokeCap.Round)
    drawCircle(color = color, radius = space.s(0.035f), center = bob, style = stroke)
    if (showFineDetail) {
        ringMark(space, color, stroke, 0.12f, 130f)
        ringMark(space, color, stroke, 0.06f, 140f)
        ringMark(space, color, stroke, 0.88f, -50f)
        ringMark(space, color, stroke, 0.94f, -40f)
    }
}

private fun DrawScope.ringMark(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    nx: Float,
    startAngle: Float,
) {
    val radius = space.s(0.05f)
    val center = space.p(nx, 0.52f)
    drawArc(
        color = color,
        startAngle = startAngle,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = stroke,
    )
}

private fun DrawScope.drawMedal(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val center = space.p(0.50f, 0.58f)
    val radius = space.s(0.26f)
    drawCircle(color = color, radius = radius, center = center, style = stroke)
    if (showFineDetail) {
        drawCircle(color = color, radius = radius * 0.78f, center = center, style = stroke)
    }
    drawPath(starPath(center, radius * 0.42f, radius * 0.18f), color, style = stroke)
    drawLine(color, space.p(0.32f, 0.12f), space.p(0.50f, 0.34f), stroke.width, StrokeCap.Round)
    drawLine(color, space.p(0.50f, 0.34f), space.p(0.68f, 0.12f), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawWatch(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val center = space.p(0.50f, 0.50f)
    val radius = space.s(0.24f)
    drawCircle(color = color, radius = radius, center = center, style = stroke)
    drawLine(color, center, pointOnArc(center, space.s(0.11f), -120f), stroke.width, StrokeCap.Round)
    drawLine(color, center, pointOnArc(center, space.s(0.16f), -20f), stroke.width, StrokeCap.Round)
    val band = space.s(0.12f)
    val inset = space.s(0.07f)
    val top = center.y - radius
    val bottom = center.y + radius
    drawLine(color, Offset(center.x - inset, top), Offset(center.x - inset, top - band), stroke.width, StrokeCap.Round)
    drawLine(color, Offset(center.x + inset, top), Offset(center.x + inset, top - band), stroke.width, StrokeCap.Round)
    drawLine(
        color,
        Offset(center.x - inset, bottom),
        Offset(center.x - inset, bottom + band),
        stroke.width,
        StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(center.x + inset, bottom),
        Offset(center.x + inset, bottom + band),
        stroke.width,
        StrokeCap.Round,
    )
    if (!showFineDetail) return
    val crown = Size(space.s(0.06f), space.s(0.08f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x + radius, center.y - crown.height / 2f),
        size = crown,
        cornerRadius = CornerRadius(space.s(0.02f), space.s(0.02f)),
        style = stroke,
    )
    listOf(-90f, 0f, 90f, 180f).forEach { degrees ->
        drawLine(
            color,
            pointOnArc(center, radius * 0.72f, degrees),
            pointOnArc(center, radius * 0.90f, degrees),
            stroke.width,
            StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawHeart(space: MarkSpace, color: Color, stroke: Stroke) {
    val leftCenter = space.p(0.36f, 0.38f)
    val rightCenter = space.p(0.64f, 0.38f)
    val radius = space.s(0.20f)
    val tip = space.p(0.50f, 0.88f)
    val half = (rightCenter.x - leftCenter.x) / 2f
    val rise = sqrt((radius * radius - half * half).coerceAtLeast(0f))
    val cleft = Offset((leftCenter.x + rightCenter.x) / 2f, leftCenter.y - rise)
    val leftFootAngle = 80f
    val rightFootAngle = 100f
    val path = Path().apply {
        moveTo(cleft.x, cleft.y)
        arcTo(
            rect = circleRect(leftCenter, radius),
            startAngleDegrees = angleDeg(leftCenter, cleft),
            sweepAngleDegrees = sweepCounterClockwise(angleDeg(leftCenter, cleft), leftFootAngle),
            forceMoveTo = false,
        )
        lineTo(tip.x, tip.y)
        lineTo(pointOnArc(rightCenter, radius, rightFootAngle).x, pointOnArc(rightCenter, radius, rightFootAngle).y)
        arcTo(
            rect = circleRect(rightCenter, radius),
            startAngleDegrees = rightFootAngle,
            sweepAngleDegrees = sweepCounterClockwise(rightFootAngle, angleDeg(rightCenter, cleft)),
            forceMoveTo = false,
        )
        close()
    }
    drawPath(path, color, style = stroke)
}

private fun DrawScope.drawCapsule(
    space: MarkSpace,
    color: Color,
    stroke: Stroke,
    showFineDetail: Boolean,
) {
    val pivot = space.p(0.50f, 0.50f)
    rotate(degrees = -20f, pivot = pivot) {
        val body = Rect(space.p(0.10f, 0.38f), space.p(0.90f, 0.62f))
        val radius = body.height / 2f
        drawRoundRect(
            color = color,
            topLeft = body.topLeft,
            size = body.size,
            cornerRadius = CornerRadius(radius, radius),
            style = stroke,
        )
        drawLine(
            color,
            Offset(body.center.x, body.top),
            Offset(body.center.x, body.bottom),
            stroke.width,
            StrokeCap.Round,
        )
        if (showFineDetail) {
            val y = body.top + body.height * 0.32f
            drawLine(
                color,
                Offset(body.left + body.width * 0.18f, y),
                Offset(body.left + body.width * 0.40f, y),
                stroke.width,
                StrokeCap.Round,
            )
        }
    }
}

private fun DrawScope.drawHourglass(space: MarkSpace, color: Color, stroke: Stroke) {
    val left = space.p(0.18f, 0.14f)
    val right = space.p(0.82f, 0.14f)
    val bottomLeft = space.p(0.18f, 0.86f)
    val bottomRight = space.p(0.82f, 0.86f)
    drawLine(color, left, right, stroke.width, StrokeCap.Round)
    drawLine(color, bottomLeft, bottomRight, stroke.width, StrokeCap.Round)
    drawLine(color, left, bottomRight, stroke.width, StrokeCap.Round)
    drawLine(color, right, bottomLeft, stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawEnvelope(space: MarkSpace, color: Color, stroke: Stroke) {
    val body = Rect(space.p(0.08f, 0.28f), space.p(0.92f, 0.92f))
    val corner = space.s(0.04f)
    drawRoundRect(
        color = color,
        topLeft = body.topLeft,
        size = body.size,
        cornerRadius = CornerRadius(corner, corner),
        style = stroke,
    )
    val peak = space.p(0.50f, 0.14f)
    drawLine(color, Offset(body.left, body.top), peak, stroke.width, StrokeCap.Round)
    drawLine(color, peak, Offset(body.right, body.top), stroke.width, StrokeCap.Round)
}

private fun DrawScope.drawSprout(space: MarkSpace, color: Color, stroke: Stroke) {
    val stemTop = space.p(0.50f, 0.48f)
    val stemBottom = space.p(0.50f, 0.92f)
    drawLine(color, stemBottom, stemTop, stroke.width, StrokeCap.Round)
    rotate(degrees = -48f, pivot = stemTop) {
        drawOval(
            color = color,
            topLeft = Offset(stemTop.x, stemTop.y - space.s(0.11f)),
            size = Size(space.s(0.34f), space.s(0.20f)),
            style = stroke,
        )
    }
    rotate(degrees = 48f, pivot = stemTop) {
        drawOval(
            color = color,
            topLeft = Offset(stemTop.x - space.s(0.34f), stemTop.y - space.s(0.11f)),
            size = Size(space.s(0.34f), space.s(0.20f)),
            style = stroke,
        )
    }
}

private fun starPath(center: Offset, outer: Float, inner: Float): Path {
    val path = Path()
    repeat(10) { index ->
        val radius = if (index % 2 == 0) outer else inner
        val point = pointOnArc(center, radius, -90f + index * 36f)
        if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    return path
}

private fun sweepCounterClockwise(from: Float, to: Float): Float {
    val clockwise = ((to - from) % 360f + 360f) % 360f
    return if (clockwise == 0f) -360f else clockwise - 360f
}

private fun crescentPath(outerCenter: Offset, outerR: Float, innerCenter: Offset, innerR: Float): Path {
    val dx = innerCenter.x - outerCenter.x
    val dy = innerCenter.y - outerCenter.y
    val dist = hypot(dx, dy).coerceAtLeast(0.0001f)
    val a = (outerR * outerR - innerR * innerR + dist * dist) / (2f * dist)
    val h = sqrt((outerR * outerR - a * a).coerceAtLeast(0f))
    val mx = outerCenter.x + a * dx / dist
    val my = outerCenter.y + a * dy / dist
    val rx = -dy * (h / dist)
    val ry = dx * (h / dist)
    val first = Offset(mx + rx, my + ry)
    val second = Offset(mx - rx, my - ry)
    val top = if (first.y <= second.y) first else second
    val bottom = if (first.y <= second.y) second else first
    return Path().apply {
        arcTo(
            rect = circleRect(outerCenter, outerR),
            startAngleDegrees = angleDeg(outerCenter, top),
            sweepAngleDegrees = sweepFartherFrom(outerCenter, outerR, top, bottom, innerCenter),
            forceMoveTo = true,
        )
        arcTo(
            rect = circleRect(innerCenter, innerR),
            startAngleDegrees = angleDeg(innerCenter, bottom),
            sweepAngleDegrees = sweepCloserTo(innerCenter, innerR, bottom, top, outerCenter),
            forceMoveTo = false,
        )
        close()
    }
}

private fun circleRect(center: Offset, radius: Float): Rect =
    Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius)

private fun angleDeg(center: Offset, point: Offset): Float =
    Math.toDegrees(atan2((point.y - center.y).toDouble(), (point.x - center.x).toDouble())).toFloat()

private fun sweepFartherFrom(
    center: Offset,
    radius: Float,
    from: Offset,
    to: Offset,
    awayFrom: Offset,
): Float = chooseSweep(center, radius, from, to) { mid -> dist2(mid, awayFrom) }

private fun sweepCloserTo(
    center: Offset,
    radius: Float,
    from: Offset,
    to: Offset,
    toward: Offset,
): Float = chooseSweep(center, radius, from, to) { mid -> -dist2(mid, toward) }

private fun chooseSweep(
    center: Offset,
    radius: Float,
    from: Offset,
    to: Offset,
    score: (Offset) -> Float,
): Float {
    val start = angleDeg(center, from)
    val end = angleDeg(center, to)
    val clockwise = ((end - start) % 360f + 360f) % 360f
    val counter = clockwise - 360f
    val clockwiseMid = pointOnArc(center, radius, start + clockwise / 2f)
    val counterMid = pointOnArc(center, radius, start + counter / 2f)
    return if (score(clockwiseMid) >= score(counterMid)) clockwise else counter
}

private fun pointOnArc(center: Offset, radius: Float, degrees: Float): Offset {
    val radians = Math.toRadians(degrees.toDouble())
    return Offset(
        center.x + radius * cos(radians).toFloat(),
        center.y + radius * sin(radians).toFloat(),
    )
}

private fun dist2(a: Offset, b: Offset): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    return dx * dx + dy * dy
}

private fun quad(start: Offset, control: Offset, end: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        u * u * start.x + 2f * u * t * control.x + t * t * end.x,
        u * u * start.y + 2f * u * t * control.y + t * t * end.y,
    )
}
