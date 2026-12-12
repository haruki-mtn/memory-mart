package jp.ac.memorymart.ui.components.printer

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import jp.ac.memorymart.domain.format.PrintFrame
import jp.ac.memorymart.domain.format.calculatePrintFrame

private enum class Playback { RUNNING, SKIPPING, FINISHED, PREVIEW }

internal class PaperPrint(initialMillis: Float?) {
    private val time = Animatable(initialMillis ?: 0f)
    private var skipStart = 0f
    private var skipClockRunning by mutableStateOf(false)
    private val startsFinished = initialMillis != null && initialMillis >= PrintAnimationSpec.TOTAL_MS
    private var playback by mutableStateOf(
        if (initialMillis == null) Playback.RUNNING else Playback.PREVIEW,
    )
    val isLive: Boolean get() = playback == Playback.RUNNING || playback == Playback.SKIPPING
    val ready: Boolean get() = startsFinished || playback == Playback.FINISHED

    // Read these values from draw and layer callbacks so the paper's text stays composed.
    fun value(sample: (Float) -> Float): Float {
        val current = sample(timelineMillis())
        if (playback != Playback.SKIPPING) return current
        return current + (sample(PrintAnimationSpec.TOTAL_MS.toFloat()) - current) * skipProgress()
    }

    fun frame(paperHeight: Int, outletHeight: Int, printingGap: Int, detachedGap: Int): PrintFrame =
        calculatePrintFrame(timelineMillis(), paperHeight, outletHeight, printingGap, detachedGap, skipProgress())

    private fun timelineMillis() = when (playback) {
        Playback.FINISHED -> PrintAnimationSpec.TOTAL_MS.toFloat()
        Playback.SKIPPING -> skipStart
        else -> time.value
    }

    private fun skipProgress(): Float = if (playback == Playback.SKIPPING && skipClockRunning) {
        FastOutSlowInEasing.transform(((time.value - skipStart) / PrintAnimationSpec.SKIP_MS).coerceIn(0f, 1f))
    } else 0f

    fun skip() {
        if (playback == Playback.RUNNING) {
            skipStart = time.value
            playback = Playback.SKIPPING
        }
    }

    fun finish() {
        if (isLive) playback = Playback.FINISHED
    }

    @Composable
    fun Play(onContact: () -> Unit) {
        LaunchedEffect(playback) {
            when (playback) {
                Playback.RUNNING -> {
                    var contacted = false
                    time.animateTo(
                        targetValue = PrintAnimationSpec.TOTAL_MS.toFloat(),
                        animationSpec = tween(PrintAnimationSpec.TOTAL_MS, easing = LinearEasing),
                    ) {
                        if (playback == Playback.RUNNING && !contacted &&
                            value >= PrintAnimationSpec.STAMP_CONTACT_MS
                        ) {
                            contacted = true
                            onContact()
                        }
                    }
                    if (playback == Playback.RUNNING) finish()
                }
                Playback.SKIPPING -> {
                    time.snapTo(skipStart)
                    skipClockRunning = true
                    time.animateTo(
                        skipStart + PrintAnimationSpec.SKIP_MS,
                        tween(PrintAnimationSpec.SKIP_MS, easing = LinearEasing),
                    )
                    finish()
                }
                Playback.FINISHED, Playback.PREVIEW -> Unit
            }
        }
    }
}

@Composable
internal fun rememberPaperPrint(previewMillis: Int?): PaperPrint {
    val reduced = LocalInspectionMode.current || animationsRemoved()
    var started by rememberSaveable { mutableStateOf(false) }
    val print = remember(previewMillis) {
        val initial = previewMillis ?: PrintAnimationSpec.TOTAL_MS.takeIf { reduced || started }
        PaperPrint(initial?.toFloat())
    }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(print) { started = true }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { print.finish() }
    print.Play {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackType.Confirm
        else HapticFeedbackType.TextHandleMove
        haptics.performHapticFeedback(type)
    }
    return print
}

