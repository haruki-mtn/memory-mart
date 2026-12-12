package jp.ac.memorymart.domain.format

import jp.ac.memorymart.data.dialogue.DialogueAnswer
import jp.ac.memorymart.domain.model.UserMemory

/**
 * 利用者の記憶は、記録にある項目だけを答える。無いことは作らない。
 */
object RecordedAnswers {
    fun answer(memory: UserMemory, question: String): DialogueAnswer {
        val recordedAt = "${memory.recordedYear}年${memory.recordedMonth}月"
        return when (question) {
            "いつの記憶ですか。" -> recorded("記録によると、${recordedAt}の記憶です。")
            "どこでの記憶ですか。" -> memory.place.recordedOrMissing { place ->
                "記録によると、${place}での記憶です。"
            }
            "誰と一緒でしたか。" -> memory.companions.recordedOrMissing { people ->
                "記録によると、${people}と一緒でした。"
            }
            "どんな気持ちでしたか。" -> memory.feeling.recordedOrMissing { feeling ->
                "『${feeling}』という記述があります。"
            }
            "誰に宛てた記憶ですか。" -> memory.deliveryTo.recordedOrMissing { to ->
                "${to}に宛てられています。"
            }
            "渡されましたか。" -> if (memory.handedOver == true) {
                recorded("記録によると、すでに渡されています。")
            } else {
                recorded("記録によると、まだ渡されていません。")
            }
            else -> missing()
        }
    }

    private fun String?.recordedOrMissing(present: (String) -> String): DialogueAnswer {
        val value = this?.trim().orEmpty()
        return if (value.isEmpty()) missing() else recorded(present(value))
    }

    private fun recorded(text: String) = DialogueAnswer(text = text, hasRecord = true)

    private fun missing() = DialogueAnswer(text = "記録がありません。", hasRecord = false)
}
