package jp.ac.memorymart.ui.market

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal enum class MarketIcon { HOME, SEARCH, ADD, BELL, PERSON, CLOSE, HEART, BACK, CLOCK, CHECK, COMMENT, CHEVRON, CAMERA }

@Composable
internal fun MarketGlyph(
    icon: MarketIcon,
    color: Color,
    size: Dp = 24.dp,
    filled: Boolean = false,
) {
    Canvas(Modifier.size(size)) {
        val unit = this.size.width / 24
        val stroke = Stroke(unit * 1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun point(x: Float, y: Float) = Offset(x * unit, y * unit)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(color, point(x1, y1), point(x2, y2), stroke.width, StrokeCap.Round)
        }

        when (icon) {
            MarketIcon.HOME -> {
                val roof = Path().apply {
                    moveTo(3 * unit, 11 * unit)
                    lineTo(12 * unit, 4 * unit)
                    lineTo(21 * unit, 11 * unit)
                    lineTo(19 * unit, 11 * unit)
                    lineTo(19 * unit, 20 * unit)
                    lineTo(5 * unit, 20 * unit)
                    lineTo(5 * unit, 11 * unit)
                    close()
                }
                drawPath(roof, color, style = stroke)
                line(12f, 15f, 12f, 20f)
            }
            MarketIcon.SEARCH -> {
                drawCircle(color, 5.5f * unit, point(10.5f, 10.5f), style = stroke)
                line(14.5f, 14.5f, 20f, 20f)
            }
            MarketIcon.ADD -> {
                line(5f, 12f, 19f, 12f)
                line(12f, 5f, 12f, 19f)
            }
            MarketIcon.CAMERA -> {
                val body = Path().apply {
                    moveTo(3 * unit, 7 * unit)
                    lineTo(8 * unit, 7 * unit)
                    lineTo(10 * unit, 4 * unit)
                    lineTo(14 * unit, 4 * unit)
                    lineTo(16 * unit, 7 * unit)
                    lineTo(21 * unit, 7 * unit)
                    lineTo(21 * unit, 20 * unit)
                    lineTo(3 * unit, 20 * unit)
                    close()
                }
                drawPath(body, color, style = stroke)
                drawCircle(color, 3.5f * unit, point(12f, 13f), style = stroke)
            }
            MarketIcon.BELL -> {
                val bell = Path().apply {
                    moveTo(4 * unit, 17 * unit)
                    quadraticTo(6 * unit, 15 * unit, 6 * unit, 11 * unit)
                    cubicTo(6 * unit, 3 * unit, 18 * unit, 3 * unit, 18 * unit, 11 * unit)
                    quadraticTo(18 * unit, 15 * unit, 20 * unit, 17 * unit)
                    close()
                }
                drawPath(bell, color, style = stroke)
                line(11f, 20f, 13f, 20f)
            }
            MarketIcon.PERSON -> {
                drawCircle(color, 3.4f * unit, point(12f, 7f), style = stroke)
                drawRoundRect(
                    color, point(5f, 14f), Size(14 * unit, 6 * unit),
                    CornerRadius(3 * unit), style = stroke,
                )
            }
            MarketIcon.CLOSE -> {
                line(6f, 6f, 18f, 18f)
                line(18f, 6f, 6f, 18f)
            }
            MarketIcon.BACK -> {
                line(5f, 12f, 20f, 12f)
                line(5f, 12f, 12f, 5f)
                line(5f, 12f, 12f, 19f)
            }
            MarketIcon.CLOCK -> {
                drawCircle(color, 8f * unit, point(12f, 12f), style = stroke)
                line(12f, 7f, 12f, 12f)
                line(12f, 12f, 15f, 14f)
            }
            MarketIcon.CHECK -> {
                line(5f, 12f, 10f, 17f)
                line(10f, 17f, 19f, 7f)
            }
            MarketIcon.CHEVRON -> {
                line(9f, 6f, 15f, 12f)
                line(15f, 12f, 9f, 18f)
            }
            MarketIcon.COMMENT -> {
                val bubble = Path().apply {
                    moveTo(7 * unit, 4 * unit)
                    lineTo(17 * unit, 4 * unit)
                    quadraticTo(21 * unit, 4 * unit, 21 * unit, 8 * unit)
                    lineTo(21 * unit, 13 * unit)
                    quadraticTo(21 * unit, 17 * unit, 17 * unit, 17 * unit)
                    lineTo(9 * unit, 17 * unit)
                    lineTo(4 * unit, 21 * unit)
                    lineTo(5 * unit, 16.5f * unit)
                    quadraticTo(3 * unit, 16 * unit, 3 * unit, 13 * unit)
                    lineTo(3 * unit, 8 * unit)
                    quadraticTo(3 * unit, 4 * unit, 7 * unit, 4 * unit)
                    close()
                }
                drawPath(bubble, color, style = stroke)
            }
            MarketIcon.HEART -> {
                val heart = Path().apply {
                    moveTo(12 * unit, 20 * unit)
                    cubicTo(10 * unit, 18 * unit, 3 * unit, 14 * unit, 3 * unit, 9 * unit)
                    cubicTo(3 * unit, 4 * unit, 9 * unit, 3 * unit, 12 * unit, 8 * unit)
                    cubicTo(15 * unit, 3 * unit, 21 * unit, 4 * unit, 21 * unit, 9 * unit)
                    cubicTo(21 * unit, 14 * unit, 14 * unit, 18 * unit, 12 * unit, 20 * unit)
                    close()
                }
                drawPath(heart, color, style = if (filled) Fill else stroke)
            }
        }
    }
}
