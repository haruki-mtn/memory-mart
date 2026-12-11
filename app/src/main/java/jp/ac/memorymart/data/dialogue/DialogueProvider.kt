package jp.ac.memorymart.data.dialogue

data class DialogueAnswer(
    val text: String,
    val hasRecord: Boolean,
)

/**
 * 記憶IDと質問文から、記録に基づく回答を返す。
 * TODO: 本物のAIに差し替えるときは、このインターフェースの実装を差し替える。
 */
interface DialogueProvider {
    suspend fun answer(memoryId: String, question: String): DialogueAnswer
}
