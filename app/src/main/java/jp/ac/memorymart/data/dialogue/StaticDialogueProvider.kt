package jp.ac.memorymart.data.dialogue

import jp.ac.memorymart.data.repository.MemoryRepository

/**
 * 台本に書かれた回答だけを返す。記録にない質問は作り出さない。
 * TODO: 本物のAIに差し替えるときは、このクラスを使わない。
 */
class StaticDialogueProvider(
    private val repository: MemoryRepository,
) : DialogueProvider {
    override suspend fun answer(memoryId: String, question: String): DialogueAnswer {
        val entry = repository.memory(memoryId)
            ?.dialogue
            ?.firstOrNull { it.question == question }
        return if (entry == null) {
            DialogueAnswer(text = "記録がありません。", hasRecord = false)
        } else {
            DialogueAnswer(text = entry.answer, hasRecord = entry.hasRecord)
        }
    }
}
