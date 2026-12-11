package jp.ac.memorymart.ui.components.printer

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

internal object PrintAnimationSpec {
    const val APPEAR_END_MS = 250
    const val FEED_END_MS = 2250
    const val STAMP_START_MS = 2450
    const val STAMP_PRESS_MS = 160
    const val STAMP_CONTACT_MS = STAMP_START_MS + STAMP_PRESS_MS
    const val STAMP_INK_MS = 80
    const val STAMP_RECOVERY_MS = 120
    const val CAPTION_START_MS = 2850
    const val ACTIONS_START_MS = 3150
    const val CUT_START_MS = ACTIONS_START_MS
    const val CUT_DURATION_MS = 400
    const val TOTAL_MS = 3650
    const val SKIP_MS = 150
    const val FEED_STEPS = 72
    const val LED_PERIOD_MS = 900
    const val LED_MIN_ALPHA = 0.4f
    const val STAMP_ALPHA = 0.9f
    const val STAMP_START_SCALE = 1.8f
    const val STAMP_COMPRESSED_SCALE = 0.96f
    const val STAMP_TILT = -12f
    val actionTravel = 12.dp

    private val pressEasing = CubicBezierEasing(0.13f, 0.72f, 0.28f, 1f)

    fun appearance(time: Float) = fraction(time, 0, APPEAR_END_MS)
    fun feed(time: Float): Float {
        val t = fraction(time, APPEAR_END_MS, FEED_END_MS)
        return t * t * (3f - 2f * t)
    }

    fun steppedFeed(time: Float): Float {
        val t = ((time.toDouble() - APPEAR_END_MS) / (FEED_END_MS - APPEAR_END_MS)).coerceIn(0.0, 1.0)
        val step = floor(t * t * (3.0 - 2.0 * t) * FEED_STEPS)
        return step.toFloat() / FEED_STEPS
    }

    fun led(time: Float): Float = if (time >= FEED_END_MS) {
        1f
    } else {
        val cycle = (time % LED_PERIOD_MS) / LED_PERIOD_MS
        LED_MIN_ALPHA + (1f - LED_MIN_ALPHA) * (0.5f + 0.5f * wave(cycle * 2f + 0.5f))
    }

    fun stampAlpha(time: Float) = STAMP_ALPHA * fraction(time, STAMP_START_MS, STAMP_START_MS + STAMP_INK_MS)

    fun stampScale(time: Float): Float = if (time <= STAMP_CONTACT_MS) {
        val press = pressEasing.transform(fraction(time, STAMP_START_MS, STAMP_CONTACT_MS))
        STAMP_START_SCALE + (1f - STAMP_START_SCALE) * press
    } else {
        // The stamp compresses briefly after contact and returns to full size.
        val recovery = fraction(time, STAMP_CONTACT_MS, STAMP_CONTACT_MS + STAMP_RECOVERY_MS)
        STAMP_COMPRESSED_SCALE + (1f - STAMP_COMPRESSED_SCALE) * FastOutSlowInEasing.transform(recovery)
    }

    fun caption(time: Float) = fraction(time, CAPTION_START_MS, ACTIONS_START_MS)
    fun actions(time: Float) = FastOutSlowInEasing.transform(fraction(time, ACTIONS_START_MS, TOTAL_MS))
    fun cut(time: Float) = LinearOutSlowInEasing.transform(fraction(time, CUT_START_MS, CUT_START_MS + CUT_DURATION_MS))

    private fun fraction(time: Float, start: Int, end: Int) =
        ((time - start) / (end - start)).coerceIn(0f, 1f)

    private fun wave(halfCycles: Float) = sin(halfCycles * PI).toFloat()
}

