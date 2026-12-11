package jp.ac.memorymart

import jp.ac.memorymart.data.dialogue.StaticDialogueProvider
import jp.ac.memorymart.data.model.DeliveryStatus
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.PackageMotif
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.domain.ReceiptFormatter
import jp.ac.memorymart.session.SessionPolicy
import jp.ac.memorymart.session.VisitorSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExhibitionLogicTest {
    @Test
    fun idleResetIsOffUnlessExhibitionMode() {
        assertFalse(SessionPolicy.idleResetEnabled(exhibitionMode = false))
        assertTrue(SessionPolicy.idleResetEnabled(exhibitionMode = true))
    }

    @Test
    fun touchOrderIsKeptWithoutDuplicates() {
        val session = VisitorSession()
        session.touch(SampleMemories.ID_SUNDAY)
        session.touch(SampleMemories.ID_SUMMER_SEA)
        session.touch(SampleMemories.ID_SUNDAY)
        assertEquals(
            listOf(SampleMemories.ID_SUNDAY, SampleMemories.ID_SUMMER_SEA),
            session.touchedIds(),
        )
    }

    @Test
    fun draftIsClippedAndResetClearsTheSession() {
        val session = VisitorSession()
        session.touch(SampleMemories.ID_TO_FUTURE)
        session.updateDraft("あ".repeat(200))
        assertEquals(140, session.draft.length)
        session.reset()
        assertTrue(session.touchedIds().isEmpty())
        assertEquals("", session.draft)
    }

    @Test
    fun receiptListsTouchedMemoriesInOpenOrderAndNeverIncludesSoldOut() {
        val session = VisitorSession()
        session.touch(SampleMemories.ID_SUNDAY)
        session.touch(SampleMemories.ID_SUMMER_SEA)
        session.touch(SampleMemories.ID_SOLD_OUT)
        session.touch(SampleMemories.ID_SOLD_OUT_GRANDFATHER)
        val titles = (session.touchedIds()).mapNotNull { SampleMemoryRepository.memory(it)?.title }
        val document = ReceiptFormatter.build(
            titles = titles,
            year = 2126,
            month = 1,
            day = 2,
            brand = "MEMORY MART",
            totalLabel = "合計",
            price = "¥0",
            closing = "あなたが触れたのは、誰かの人生でした。",
        )
        val lines = document.printable.split('\n')
        assertEquals("MEMORY MART", lines[0])
        assertEquals("2126.01.02", lines[1])
        assertTrue(lines[3].startsWith("日曜日の朝"))
        assertTrue(lines[3].endsWith("¥0"))
        assertTrue(lines[4].startsWith("夏の海"))
        assertTrue(document.printable.indexOf("日曜日の朝") < document.printable.indexOf("夏の海"))
        assertTrue(document.printable.indexOf("合計") > document.printable.indexOf("夏の海"))
        assertEquals("あなたが触れたのは、誰かの人生でした。", lines.last())
        assertFalse(document.printable.contains("母の声"))
        assertFalse(document.printable.contains("祖父の笑い声"))
        assertEquals(3, "¥0".toRegex().findAll(document.printable).count())
    }

    @Test
    fun receiptHoldsEveryShelfMemory() {
        val titles = SampleMemories.all.map { it.title }
        val document = ReceiptFormatter.build(
            titles = titles,
            year = 2126,
            month = 11,
            day = 13,
            brand = "MEMORY MART",
            totalLabel = "合計",
            price = "¥0",
            closing = "あなたが触れたのは、誰かの人生でした。",
        )
        assertEquals(20, document.items.size)
        assertEquals(titles, document.items.map { it.label })
        assertEquals("あなたが触れたのは、誰かの人生でした。", document.printable.split('\n').last())
        assertEquals(21, "¥0".toRegex().findAll(document.printable).count())
    }

    @Test
    fun sampleScriptStaysIntact() {
        assertEquals(20, SampleMemories.all.size)
        assertEquals(
            listOf(
                MemoryCategory.DRINK,
                MemoryCategory.SNACK,
                MemoryCategory.CAN,
                MemoryCategory.DELIVERY,
            ),
            MemoryCategory.entries,
        )
        MemoryCategory.entries.forEach { category ->
            assertEquals(5, SampleMemories.all.count { it.category == category })
        }
        assertEquals(
            listOf("夏の海", "雨上がりの匂い", "夜更けの静けさ", "初雪の朝", "花火の夜"),
            SampleMemories.all.filter { it.category == MemoryCategory.DRINK }.map { it.title },
        )
        assertEquals(
            listOf("日曜日の朝", "放課後の帰り道", "文化祭の前夜", "夜のリビング", "昼休みの教室"),
            SampleMemories.all.filter { it.category == MemoryCategory.SNACK }.map { it.title },
        )
        assertEquals(
            listOf("言えなかった言葉", "祖母のレシピ", "初めての一人暮らし", "最後の試合", "父の腕時計"),
            SampleMemories.all.filter { it.category == MemoryCategory.CAN }.map { it.title },
        )
        assertEquals(
            listOf("100年後のあなたへ", "出せなかった手紙", "生まれてくる子へ", "両親へのありがとう", "十年後の自分へ"),
            SampleMemories.all.filter { it.category == MemoryCategory.DELIVERY }.map { it.title },
        )
        assertTrue(
            SampleMemories.all.filter { it.category != MemoryCategory.DELIVERY }.all { it.delivery == null },
        )
        assertEquals(
            (1..20).map { "MM-2026-%04d".format(it) },
            SampleMemories.all.map { it.recordNo },
        )
        assertEquals(SampleMemories.all.map { it.id }.toSet().size, SampleMemories.all.size)
        assertTrue(SampleMemories.all.all { it.tags.size in 2..3 })

        val sea = SampleMemoryRepository.memory(SampleMemories.ID_SUMMER_SEA)!!
        assertEquals(PackageMotif.ORANGE, sea.motif)
        assertEquals("2026年8月", sea.recordedAt)
        assertEquals("17歳・高校生", sea.recorderProfile)
        assertEquals("海沿いの町", sea.place)
        assertEquals(
            listOf("その日は誰と一緒にいたのですか。", "どんな気持ちでしたか。", "その日の天気はどうでしたか。"),
            sea.dialogue.take(3).map { it.question },
        )
        assertEquals(listOf(true, true, true, false), sea.dialogue.map { it.hasRecord })
        assertEquals("その後の関係については、保存された記録がありません。", sea.dialogue.last().answer)
        assertEquals(listOf("memory_01_1", "memory_01_2"), sea.photos.map { it.resName })

        val unspoken = SampleMemoryRepository.memory(SampleMemories.ID_UNSPOKEN)!!
        assertEquals("2026年3月", unspoken.recordedAt)
        assertEquals(listOf(false, true, true, false), unspoken.dialogue.map { it.hasRecord })

        val sunday = SampleMemoryRepository.memory(SampleMemories.ID_SUNDAY)!!
        assertEquals("2026年5月", sunday.recordedAt)
        assertEquals("記録によると、寝坊しています。", sunday.dialogue[2].answer)
        assertEquals("保存された記録がありません。", sunday.dialogue.last().answer)

        val alone = SampleMemoryRepository.memory(SampleMemories.ID_ALONE)!!
        assertEquals(PackageMotif.KEY, alone.motif)
        assertEquals("記録によると、コンビニのおにぎりを食べています。", alone.dialogue.first().answer)

        val letter = SampleMemoryRepository.memory(SampleMemories.ID_TO_FUTURE)!!
        assertEquals("2026年11月", letter.recordedAt)
        assertEquals("そちらの世界でも、朝は来ていますか。", letter.letterBody)
        assertEquals("100年後の、見知らぬ誰か", letter.delivery?.to)
        assertEquals(DeliveryStatus.IN_TRANSIT, letter.delivery?.status)
        assertTrue(letter.photos.isEmpty())
        assertNull(letter.audioCaption)
        assertEquals("記録によると、31歳の会社員です。それ以上の情報はありません。", letter.dialogue[1].answer)
        assertEquals("記録がありません。", letter.dialogue.last().answer)

        val unsent = SampleMemoryRepository.memory(SampleMemories.ID_UNSENT)!!
        assertEquals("あの日は、ごめん。本当は、ずっとそう言いたかった。", unsent.letterBody)
        assertEquals("喧嘩をした友人（名前は記録されていません）", unsent.delivery?.to)
        assertEquals(DeliveryStatus.NOT_SHIPPED, unsent.delivery?.status)
        assertTrue(unsent.photos.isEmpty())
        assertNull(unsent.audioCaption)

        val child = SampleMemoryRepository.memory(SampleMemories.ID_CHILD)!!
        assertEquals("あなたに会える日を、毎朝、数えています。", child.letterBody)
        assertEquals("これから生まれる子", child.delivery?.to)
        assertEquals(DeliveryStatus.IN_TRANSIT, child.delivery?.status)
        assertTrue(child.photos.isEmpty())
        assertNull(child.audioCaption)

        val quiet = SampleMemoryRepository.memory(SampleMemories.ID_QUIET_NIGHT)!!
        assertEquals(listOf(true, true, false, false), quiet.dialogue.map { it.hasRecord })
        assertEquals("記録に、誰かに話したという記述はありません。", quiet.dialogue.last().answer)

        assertEquals(
            listOf("母の声", "祖父の笑い声"),
            SampleMemories.soldOutItems.map { it.title },
        )
        assertEquals("母の声", SampleMemories.soldOut.title)
        assertEquals(SampleMemories.ID_SOLD_OUT, SampleMemories.soldOut.id)
        val soldOutIds = SampleMemories.soldOutItems.map { it.id }.toSet()
        assertTrue(SampleMemories.all.none { it.id in soldOutIds })
        assertEquals(2, SampleMemoryRepository.soldOutItems().size)
        assertNull(SampleMemoryRepository.memory(SampleMemories.ID_SOLD_OUT_GRANDFATHER))
    }

    @Test
    fun staticDialogueDoesNotInventAMissingRecord() = runBlocking {
        val provider = StaticDialogueProvider(SampleMemoryRepository)
        val recorded = provider.answer(SampleMemories.ID_SUMMER_SEA, "その日は誰と一緒にいたのですか。")
        val missing = provider.answer(SampleMemories.ID_SUMMER_SEA, "その後、友人とはどうなりましたか。")
        assertTrue(recorded.hasRecord)
        assertFalse(missing.hasRecord)
        assertEquals("その後の関係については、保存された記録がありません。", missing.text)
    }
}
