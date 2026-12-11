package jp.ac.memorymart.ui.components.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * 線の太さは描画枠の高さに対する比率。色はテーマ色とその透明度だけを使う。
 */
internal object IllustrationStyle {
    const val strokeRatio = 0.014f
    const val margin = 0.07f
    const val aspect = 3f / 4f
    const val lineAlpha = 0.62f
    const val soldOutAlpha = 0.30f
    const val liquidAlpha = 0.20f
    const val labelAlpha = 0.20f
    const val nightAlpha = 0.28f
    const val softAlpha = 0.18f
    const val bandAlpha = 0.25f
    const val sideAlpha = 0.12f
    const val tapeAlpha = 0.09f
    const val wrinkleAlpha = 0.28f

    /** これより広い描画枠のときだけ、気泡や衣の点などの細部を描く。 */
    val fineDetailMin = 200.dp

    /**
     * 棚カードがクロップする前に使っていたイラスト枠の幅/高さ。
     * 棚カードはこの比率から決まる縮尺のまま、縦の窓だけを切る。
     */
    const val uncroppedArtAspect = 0.78f

    /** 商品の底が揃う正規化 y。棚の板より上。 */
    const val productFootY = 0.90f

    /** 棚の板。商品の底より下に引く。 */
    const val shelfBoardY = 0.985f
}

internal data class IllustrationPalette(
    val line: Color,
    val soldOut: Color,
    val liquid: Color,
    val label: Color,
    val body: Color,
    val tape: Color,
    val paper: Color,
    val shelf: Color,
    val wrinkle: Color,
    val night: Color,
    val soft: Color,
    val band: Color,
    val side: Color,
)

internal fun motifStroke(base: Stroke): Stroke = Stroke(
    width = base.width * 0.70f,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

internal fun hairlineStroke(base: Stroke): Stroke = Stroke(
    width = base.width * 0.62f,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

internal class Frame(
    val rect: Rect,
    private val contentScale: Float = 1f,
    private val pivotX: Float = 0.5f,
    private val pivotY: Float = IllustrationStyle.productFootY,
) {
    val left: Float get() = rect.left
    val top: Float get() = rect.top
    val right: Float get() = rect.right
    val bottom: Float get() = rect.bottom
    val width: Float get() = rect.width * contentScale
    val height: Float get() = rect.height * contentScale

    fun x(n: Float): Float = rect.left + (pivotX + (n - pivotX) * contentScale) * rect.width

    fun y(n: Float): Float = rect.top + (pivotY + (n - pivotY) * contentScale) * rect.height

    fun o(nx: Float, ny: Float): Offset = Offset(x(nx), y(ny))

    fun square(cx: Float, cy: Float, sideOverWidth: Float): Rect {
        val side = width * sideOverWidth
        val c = o(cx, cy)
        return Rect(c.x - side / 2f, c.y - side / 2f, c.x + side / 2f, c.y + side / 2f)
    }

    /** 位置と長さだけを縮める。線の太さは、呼び出し側が縮尺前の枠から決める。 */
    fun scaledAbout(pivotX: Float, pivotY: Float, scale: Float): Frame {
        if (scale == 1f) return this
        return Frame(rect, scale, pivotX, pivotY)
    }
}

internal fun frameOf(size: Size): Frame {
    val marginX = size.width * IllustrationStyle.margin
    val marginY = size.height * IllustrationStyle.margin
    val availW = (size.width - marginX * 2f).coerceAtLeast(0f)
    val availH = (size.height - marginY * 2f).coerceAtLeast(0f)
    if (availW <= 0f || availH <= 0f) return Frame(Rect.Zero)
    val target = IllustrationStyle.aspect
    val boxW: Float
    val boxH: Float
    if (availW / availH > target) {
        boxH = availH
        boxW = availH * target
    } else {
        boxW = availW
        boxH = availW / target
    }
    val left = (size.width - boxW) / 2f
    val top = (size.height - boxH) / 2f
    return Frame(Rect(left, top, left + boxW, top + boxH))
}

internal fun DrawScope.drawShelfLine(frame: Frame, color: Color, strokeWidth: Float) {
    val y = frame.y(IllustrationStyle.shelfBoardY)
    drawLine(
        color = color,
        start = Offset(frame.x(0.06f), y),
        end = Offset(frame.x(0.94f), y),
        strokeWidth = strokeWidth * 0.7f,
        cap = StrokeCap.Round,
    )
}
