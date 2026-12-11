package jp.ac.memorymart.data.memory

import jp.ac.memorymart.data.model.DeliveryInfo
import jp.ac.memorymart.data.model.DeliveryStatus
import jp.ac.memorymart.data.model.DialogueEntry
import jp.ac.memorymart.data.model.Memory
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.PackageMotif

data class MemoryDraft(
    val category: MemoryCategory,
    val motif: PackageMotif,
    val title: String,
    val summary: String,
    val background: String?,
    val recordedYear: Int,
    val recordedMonth: Int,
    val place: String?,
    val companions: String?,
    val feeling: String?,
    val keywords: List<String>,
    val deliveryTo: String?,
    val handedOver: Boolean?,
)

data class UserMemory(
    val id: String,
    val ownerUid: String,
    val category: MemoryCategory,
    val motif: PackageMotif,
    val title: String,
    val summary: String,
    val background: String?,
    val recordedYear: Int,
    val recordedMonth: Int,
    val place: String?,
    val companions: String?,
    val feeling: String?,
    val keywords: List<String>,
    val deliveryTo: String?,
    val handedOver: Boolean?,
    val recordNo: String,
    val createdAtMillis: Long?,
)

private const val Recorder = "あなた"

fun UserMemory.toMemory(): Memory {
    val feelingWord = feeling?.trim()?.takeIf { it.isNotEmpty() }
    val recordedAt = "${recordedYear}年${recordedMonth}月"
    return Memory(
        id = id,
        category = category,
        motif = motif,
        title = title,
        recordNo = recordNo,
        recorderProfile = Recorder,
        place = place?.trim().orEmpty(),
        tags = listOfNotNull(feelingWord),
        recordedAt = recordedAt,
        summary = summary,
        background = background?.trim().orEmpty(),
        ingredients = keywords,
        containsNote = feelingWord.orEmpty(),
        photos = emptyList(),
        audioCaption = null,
        dialogue = dialogueQuestions(category).map { question ->
            DialogueEntry(question = question, answer = "", hasRecord = true)
        },
        letterBody = null,
        delivery = if (category == MemoryCategory.DELIVERY) {
            DeliveryInfo(
                to = deliveryTo?.trim().orEmpty(),
                status = if (handedOver == true) DeliveryStatus.IN_TRANSIT else DeliveryStatus.NOT_SHIPPED,
            )
        } else {
            null
        },
    )
}

fun dialogueQuestions(category: MemoryCategory): List<String> {
    val shared = listOf("いつの記憶ですか。", "どこでの記憶ですか。")
    val tail = listOf("どんな気持ちでしたか。")
    return if (category == MemoryCategory.DELIVERY) {
        shared + listOf("誰に宛てた記憶ですか。", "渡されましたか。") + tail
    } else {
        shared + listOf("誰と一緒でしたか。") + tail
    }
}
