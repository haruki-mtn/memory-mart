package jp.ac.memorymart.domain.format

import jp.ac.memorymart.ui.components.printer.PrintAnimationSpec
import kotlin.math.roundToInt

internal data class PrintFrame(
    val fedPixels: Int,
    val clipTop: Int,
    val outletTop: Int,
    val outletHeight: Int,
    val outletAlpha: Float,
) {
    fun paperTop(paperHeight: Int): Int = clipTop + fedPixels - paperHeight
}

internal fun calculatePrintFrame(
    millis: Float,
    paperHeight: Int,
    outletHeight: Int,
    printingGap: Int,
    detachedGap: Int,
    skipProgress: Float = 0f,
): PrintFrame {
    val cut = PrintAnimationSpec.cut(millis)
    val remaining = (1f - cut) * (1f - skipProgress)
    val fed = PrintAnimationSpec.steppedFeed(millis)
    val fedPixels = (paperHeight * (fed + (1f - fed) * skipProgress)).roundToInt()
    val outletTop = ((printingGap - detachedGap) * remaining).roundToInt()
    val clipTop = ((printingGap + outletHeight - detachedGap) * remaining).roundToInt()
    return PrintFrame(fedPixels, clipTop, outletTop, clipTop - outletTop, remaining)
}
