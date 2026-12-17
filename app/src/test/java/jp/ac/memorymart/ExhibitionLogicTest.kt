package jp.ac.memorymart

import jp.ac.memorymart.data.dialogue.RecordedDialogueProvider
import jp.ac.memorymart.domain.model.DialogueEntry
import jp.ac.memorymart.session.SessionPolicy
import jp.ac.memorymart.session.VisitorSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        session.touch(TestFixtures.windowPost.id)
        session.touch(TestFixtures.lunchPost.id)
        session.touch(TestFixtures.windowPost.id)
        assertEquals(
            listOf(TestFixtures.windowPost.id, TestFixtures.lunchPost.id),
            session.touchedIds(),
        )
    }

    @Test
    fun resetClearsTouchedMemories() {
        val session = VisitorSession()
        session.touch(TestFixtures.letterPost.id)
        session.reset()
        assertTrue(session.touchedIds().isEmpty())
    }

    @Test
    fun recordedDialogueDoesNotInventAMissingRecord() = runBlocking {
        val memory = TestFixtures.memory.copy(dialogue = listOf(
            DialogueEntry("いつの記憶ですか。", "記録によると、2026年の記憶です。", true),
            DialogueEntry("何を話しましたか。", "話した内容の記録がありません。", false),
        ))
        val provider = RecordedDialogueProvider { id -> memory.takeIf { it.id == id } }
        val recorded = provider.answer(memory.id, "いつの記憶ですか。")
        val missing = provider.answer(memory.id, "何を話しましたか。")
        assertTrue(recorded.hasRecord)
        assertFalse(missing.hasRecord)
        assertEquals("話した内容の記録がありません。", missing.text)
        assertFalse(provider.answer(memory.id, "何を見ましたか。").hasRecord)
        assertFalse(provider.answer("unknown", "いつの記憶ですか。").hasRecord)
    }
}
