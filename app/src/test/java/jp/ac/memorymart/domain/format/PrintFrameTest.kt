package jp.ac.memorymart.domain.format

import jp.ac.memorymart.ui.components.printer.PrintAnimationSpec
import jp.ac.memorymart.domain.format.calculatePrintFrame
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintFrameTest {
    @Test
    fun paperFeedsMonotonicallyInWholePixelsAndStopsBeforeTheStamp() {
        for (height in listOf(1, 264, 791, 1403)) {
            var previous = 0
            for (ms in 0..PrintAnimationSpec.STAMP_START_MS) {
                val frame = frame(ms, height)
                val fed: Int = frame.fedPixels
                assertTrue("Time ${ms}ms, paper ${height}px", fed in previous..height)
                assertEquals(frame.clipTop, frame.outletTop + frame.outletHeight)
                assertEquals(frame.clipTop + fed, frame.paperTop(height) + height)
                assertEquals(10, frame.outletHeight)
                assertEquals(1f, frame.outletAlpha, 0f)
                previous = fed
            }
            assertEquals(0, frame(PrintAnimationSpec.APPEAR_END_MS, height).fedPixels)
            assertEquals(height, frame(PrintAnimationSpec.FEED_END_MS, height).fedPixels)
            assertEquals(frame(1250, height), frame(1251, height))
            assertEquals(frame(PrintAnimationSpec.FEED_END_MS, height), frame(PrintAnimationSpec.STAMP_START_MS, height))
        }
    }

    @Test
    fun cutAndSkipEndAtTheSameFixedPaperPosition() {
        val height = 791
        val beforeCut = frame(PrintAnimationSpec.CUT_START_MS, height)
        assertEquals(6, beforeCut.clipTop)
        assertEquals(10, beforeCut.outletHeight)
        val cutting = frame(PrintAnimationSpec.CUT_START_MS + PrintAnimationSpec.CUT_DURATION_MS / 2, height)
        assertTrue(cutting.outletHeight in 1 until beforeCut.outletHeight)
        var previous = beforeCut
        for (ms in PrintAnimationSpec.CUT_START_MS..PrintAnimationSpec.TOTAL_MS) {
            val current = frame(ms, height)
            assertTrue(current.clipTop in 0..previous.clipTop)
            assertTrue(current.outletTop in previous.outletTop..0)
            assertTrue(current.outletHeight in 0..previous.outletHeight)
            previous = current
        }
        val finished = frame(PrintAnimationSpec.TOTAL_MS, height)
        assertEquals(0, finished.outletHeight)
        assertEquals(0, finished.paperTop(height))
        assertEquals(finished, frame(800, height, skip = 1f))
    }

    private fun frame(ms: Int, height: Int, skip: Float = 0f) =
        calculatePrintFrame(ms.toFloat(), height, outletHeight = 10, printingGap = 12, detachedGap = 16, skipProgress = skip)
}
