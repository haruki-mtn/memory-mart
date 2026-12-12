package jp.ac.memorymart.domain.format

import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.domain.format.MemoryLabelFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryLabelFormatterTest {
    @Test
    fun ingredientsJoinRecordedElementsAndAppendTheRecordedFeeling() {
        val format = "（一部に%1\$sを含む）"
        SampleMemories.all.forEach { memory ->
            assertEquals(
                memory.ingredients.joinToString("、") + "（一部に${memory.containsNote}を含む）",
                MemoryLabelFormatter.ingredientsText(memory, format),
            )
        }
        val sea = SampleMemories.all.first { it.id == SampleMemories.ID_SUMMER_SEA }
        assertEquals(
            "夏休み、友人二人、海、日差し（一部に名残惜しさを含む）",
            MemoryLabelFormatter.ingredientsText(sea, format),
        )
    }

    @Test
    fun contentVolumeCountsRecordedTextAndOmitsMissingMedia() {
        SampleMemories.all.forEach { memory ->
            val text = MemoryLabelFormatter.contentVolumeText(memory)
            val expectedChars = countable(memory.summary) +
                countable(memory.background) +
                countable(memory.letterBody.orEmpty())
            assertTrue(text.startsWith("${expectedChars}文字"))
            if (memory.photos.isEmpty()) {
                assertFalse(text.contains("写真"))
            } else {
                assertTrue(text.contains("／写真${memory.photos.size}枚"))
            }
            if (memory.audioCaption == null) {
                assertFalse(text.contains("音声"))
            } else {
                assertTrue(text.contains("／音声1点"))
            }
        }
        val unspoken = SampleMemories.all.first { it.id == SampleMemories.ID_UNSPOKEN }
        assertFalse(MemoryLabelFormatter.contentVolumeText(unspoken).contains("音声"))
        val letter = SampleMemories.all.first { it.id == SampleMemories.ID_TO_FUTURE }
        val letterVolume = MemoryLabelFormatter.contentVolumeText(letter)
        assertFalse(letterVolume.contains("／"))
        assertTrue(letterVolume.endsWith("文字"))
    }

    @Test
    fun rewritingTheRecordChangesTheVolume() {
        val original = SampleMemories.all.first { it.id == SampleMemories.ID_SUMMER_SEA }
        val rewritten = original.copy(summary = original.summary + "もう一文。")
        assertTrue(
            MemoryLabelFormatter.contentVolumeText(original) !=
                MemoryLabelFormatter.contentVolumeText(rewritten),
        )
    }

    @Test
    fun expiryFollowsTheShelf() {
        assertEquals(
            "開封後は、お早めに",
            MemoryLabelFormatter.expiryText(
                MemoryCategory.DRINK,
                drink = "開封後は、お早めに",
                snack = "思い出した、その日まで",
                can = "開けるまで、ずっと",
                delivery = "お届けするまで",
            ),
        )
        assertEquals(
            "思い出した、その日まで",
            MemoryLabelFormatter.expiryText(
                MemoryCategory.SNACK,
                drink = "開封後は、お早めに",
                snack = "思い出した、その日まで",
                can = "開けるまで、ずっと",
                delivery = "お届けするまで",
            ),
        )
        assertEquals(
            "開けるまで、ずっと",
            MemoryLabelFormatter.expiryText(
                MemoryCategory.CAN,
                drink = "開封後は、お早めに",
                snack = "思い出した、その日まで",
                can = "開けるまで、ずっと",
                delivery = "お届けするまで",
            ),
        )
        assertEquals(
            "お届けするまで",
            MemoryLabelFormatter.expiryText(
                MemoryCategory.DELIVERY,
                drink = "開封後は、お早めに",
                snack = "思い出した、その日まで",
                can = "開けるまで、ずっと",
                delivery = "お届けするまで",
            ),
        )
    }

    private fun countable(text: String): Int = text.count { !it.isWhitespace() }
}
