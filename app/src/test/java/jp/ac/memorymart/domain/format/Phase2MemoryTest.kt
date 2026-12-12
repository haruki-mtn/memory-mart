package jp.ac.memorymart.domain.format

import jp.ac.memorymart.domain.model.UserMemory
import jp.ac.memorymart.domain.model.toMemory
import jp.ac.memorymart.domain.model.DeliveryStatus
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.domain.format.MemoryLabelFormatter
import jp.ac.memorymart.domain.format.RecordedAnswers
import jp.ac.memorymart.domain.format.RecordNumbers
import jp.ac.memorymart.domain.format.ShelfMotifs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2MemoryTest {
    @Test
    fun recordNumberUsesFiveAlphanumericsFromTheId() {
        assertEquals("MM-2026-UAB12C", RecordNumbers.from(2026, "ab-12c"))
        assertEquals("MM-1990-U00000", RecordNumbers.from(1990, "---"))
    }

    @Test
    fun eachShelfHasFiveMotifs() {
        MemoryCategory.entries.forEach { category ->
            val choices = ShelfMotifs.of(category)
            assertEquals(5, choices.size)
            assertEquals(5, choices.map { it.motif }.toSet().size)
        }
    }

    @Test
    fun userMemoryMapsOntoTheExistingDetailShape() {
        val saved = sample(category = MemoryCategory.SNACK, motif = PackageMotif.TOAST)
        val memory = saved.toMemory()
        assertEquals("あなた", memory.recorderProfile)
        assertNull(memory.letterBody)
        assertTrue(memory.photos.isEmpty())
        assertNull(memory.audioCaption)
        assertEquals(listOf("あたたかい"), memory.tags)
        assertEquals("2026年11月", memory.recordedAt)
        assertEquals("海沿い", memory.place)
        assertNull(memory.delivery)
        assertEquals(
            listOf("いつの記憶ですか。", "どこでの記憶ですか。", "誰と一緒でしたか。", "どんな気持ちでしたか。"),
            memory.dialogue.map { it.question },
        )
    }

    @Test
    fun deliveryMemoryUsesTheSlipAndTheAddressedQuestions() {
        val saved = sample(
            category = MemoryCategory.DELIVERY,
            motif = PackageMotif.ENVELOPE,
            deliveryTo = "妹",
            handedOver = true,
        )
        val memory = saved.toMemory()
        assertEquals("妹", memory.delivery?.to)
        assertEquals(DeliveryStatus.IN_TRANSIT, memory.delivery?.status)
        assertTrue(memory.dialogue.any { it.question == "誰に宛てた記憶ですか。" })
        assertTrue(memory.dialogue.any { it.question == "渡されましたか。" })
        assertFalse(memory.dialogue.any { it.question == "誰と一緒でしたか。" })
    }

    @Test
    fun recordedAnswersStayInsideTheWrittenFields() {
        val full = sample(category = MemoryCategory.DRINK, motif = PackageMotif.ORANGE)
        assertEquals("記録によると、2026年11月の記憶です。", RecordedAnswers.answer(full, "いつの記憶ですか。").text)
        assertTrue(RecordedAnswers.answer(full, "どこでの記憶ですか。").hasRecord)
        assertEquals("記録によると、友人と一緒でした。", RecordedAnswers.answer(full, "誰と一緒でしたか。").text)
        assertEquals("『あたたかい』という記述があります。", RecordedAnswers.answer(full, "どんな気持ちでしたか。").text)

        val sparse = full.copy(place = "  ", companions = null, feeling = "")
        listOf("どこでの記憶ですか。", "誰と一緒でしたか。", "どんな気持ちでしたか。").forEach { question ->
            val answer = RecordedAnswers.answer(sparse, question)
            assertEquals("記録がありません。", answer.text)
            assertFalse(answer.hasRecord)
        }

        val posted = full.copy(deliveryTo = "妹", handedOver = true)
        val waiting = posted.copy(handedOver = false)
        assertTrue(RecordedAnswers.answer(posted, "渡されましたか。").hasRecord)
        assertTrue(RecordedAnswers.answer(waiting, "渡されましたか。").hasRecord)
        assertEquals("記録によると、すでに渡されています。", RecordedAnswers.answer(posted, "渡されましたか。").text)
        assertEquals("記録によると、まだ渡されていません。", RecordedAnswers.answer(waiting, "渡されましたか。").text)
        assertEquals("妹に宛てられています。", RecordedAnswers.answer(posted, "誰に宛てた記憶ですか。").text)
    }

    @Test
    fun ingredientsOmitTheContainsNoteWhenItIsBlank() {
        val format = "（一部に%1\$sを含む）"
        val sea = SampleMemories.all.first { it.id == SampleMemories.ID_SUMMER_SEA }
        val blank = sea.copy(containsNote = "", ingredients = emptyList())
        assertEquals("", MemoryLabelFormatter.ingredientsText(blank, format))
        assertEquals("海", MemoryLabelFormatter.ingredientsText(blank.copy(ingredients = listOf("海")), format))
    }

    private fun sample(
        category: MemoryCategory,
        motif: PackageMotif,
        deliveryTo: String? = null,
        handedOver: Boolean? = null,
    ) = UserMemory(
        id = "11111111-2222-3333-4444-555555555555",
        ownerUid = "user",
        category = category,
        motif = motif,
        title = "題",
        summary = "概要",
        background = "背景",
        recordedYear = 2026,
        recordedMonth = 11,
        place = "海沿い",
        companions = "友人",
        feeling = "あたたかい",
        keywords = listOf("海"),
        deliveryTo = deliveryTo,
        handedOver = handedOver,
        recordNo = "MM-2026-U11111",
        createdAtMillis = null,
    )
}
