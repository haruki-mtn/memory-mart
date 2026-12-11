package jp.ac.memorymart.data.dialogue

import jp.ac.memorymart.data.AppGraph
import jp.ac.memorymart.data.memory.UserMemory
import jp.ac.memorymart.domain.RecordedAnswers

class RecordedDialogueProvider(
    private val findMemory: (String) -> UserMemory? = { AppGraph.userMemories.memory(it) },
) : DialogueProvider {
    override suspend fun answer(memoryId: String, question: String): DialogueAnswer {
        val memory = findMemory(memoryId)
            ?: return DialogueAnswer(text = "記録がありません。", hasRecord = false)
        return RecordedAnswers.answer(memory, question)
    }
}
