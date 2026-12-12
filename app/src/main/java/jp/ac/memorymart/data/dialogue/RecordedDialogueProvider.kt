package jp.ac.memorymart.data.dialogue

import jp.ac.memorymart.domain.model.Memory

class RecordedDialogueProvider(
    private val findMemory: (String) -> Memory?,
) : DialogueProvider {
    override suspend fun answer(memoryId: String, question: String): DialogueAnswer {
        val entry = findMemory(memoryId)?.dialogue?.firstOrNull { it.question == question }
            ?: return DialogueAnswer(text = "記録がありません。", hasRecord = false)
        return DialogueAnswer(entry.answer, entry.hasRecord)
    }
}
