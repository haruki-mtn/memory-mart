package jp.ac.memorymart.data.dialogue

import jp.ac.memorymart.domain.model.UserMemory
import jp.ac.memorymart.domain.format.RecordedAnswers

class RecordedDialogueProvider(
    private val findMemory: (String) -> UserMemory?,
) : DialogueProvider {
    override suspend fun answer(memoryId: String, question: String): DialogueAnswer {
        val memory = findMemory(memoryId)
            ?: return DialogueAnswer(text = "記録がありません。", hasRecord = false)
        return RecordedAnswers.answer(memory, question)
    }
}
