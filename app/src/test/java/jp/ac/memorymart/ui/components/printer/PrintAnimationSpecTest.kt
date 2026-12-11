package jp.ac.memorymart.ui.components.printer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintAnimationSpecTest {
    @Test
    fun sequenceEndsInsideFourSeconds() {
        val spec = PrintAnimationSpec
        assertTrue(spec.TOTAL_MS in 3500..4000)
        assertTrue(spec.APPEAR_END_MS < spec.FEED_END_MS)
        assertTrue(spec.FEED_END_MS < spec.STAMP_START_MS)
        assertTrue(spec.STAMP_CONTACT_MS + spec.STAMP_RECOVERY_MS <= spec.CAPTION_START_MS)
        assertTrue(spec.CAPTION_START_MS < spec.ACTIONS_START_MS)
        assertEquals(1f, spec.actions(spec.TOTAL_MS.toFloat()), 0f)
    }

    @Test
    fun paperStartsHiddenAndFeedsInSmallDiscreteSteps() {
        val spec = PrintAnimationSpec
        assertEquals(0f, spec.steppedFeed(spec.APPEAR_END_MS.toFloat()), 0f)
        assertEquals(spec.steppedFeed(1250f), spec.steppedFeed(1251f), 0f)
        assertTrue(spec.feed(1250f) - spec.feed(1050f) > spec.feed(450f) - spec.feed(250f))
        assertEquals(1f, spec.steppedFeed(spec.FEED_END_MS.toFloat()), 0f)
    }

    @Test
    fun stampStartsLargeThenCompressesAndSettles() {
        val spec = PrintAnimationSpec
        assertEquals(1.8f, spec.stampScale(spec.STAMP_START_MS.toFloat()), 0f)
        assertEquals(0f, spec.stampAlpha(spec.STAMP_START_MS.toFloat()), 0f)
        assertEquals(0.9f, spec.stampAlpha((spec.STAMP_START_MS + spec.STAMP_INK_MS).toFloat()), 0f)
        assertEquals(1f, spec.stampScale(spec.STAMP_CONTACT_MS.toFloat()), 0f)
        assertEquals(0.96f, spec.stampScale(spec.STAMP_CONTACT_MS + 0.01f), 0.001f)
        assertEquals(1f, spec.stampScale((spec.STAMP_CONTACT_MS + spec.STAMP_RECOVERY_MS).toFloat()), 0f)
    }

    @Test
    fun outletDetachesDuringTheExistingActionsInterval() {
        val spec = PrintAnimationSpec
        assertEquals(3150, spec.CUT_START_MS)
        assertEquals(spec.ACTIONS_START_MS, spec.CUT_START_MS)
        assertEquals(400, spec.CUT_DURATION_MS)
        assertEquals(0f, spec.cut(3150f), 0f)
        assertTrue(spec.cut(3350f) in 0f..1f && spec.cut(3350f) != 1f && spec.cut(3350f) != 0f)
        assertEquals(1f, spec.cut(3550f), 0f)
        assertEquals(3650, spec.TOTAL_MS)
    }
}

