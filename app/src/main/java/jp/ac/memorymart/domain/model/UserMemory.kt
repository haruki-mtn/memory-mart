package jp.ac.memorymart.domain.model


data class UserMemory(
    val id: String,
    val ownerUid: String,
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
        dialogue = dialogueQuestions(deliveryTo != null || handedOver != null).map { question ->
            DialogueEntry(question = question, answer = "", hasRecord = true)
        },
        letterBody = null,
        delivery = if (deliveryTo != null || handedOver != null) {
            DeliveryInfo(
                to = deliveryTo?.trim().orEmpty(),
                status = if (handedOver == true) DeliveryStatus.IN_TRANSIT else DeliveryStatus.NOT_SHIPPED,
            )
        } else {
            null
        },
    )
}

fun dialogueQuestions(addressed: Boolean): List<String> {
    val shared = listOf("いつの記憶ですか。", "どこでの記憶ですか。")
    val tail = listOf("どんな気持ちでしたか。")
    return if (addressed) {
        shared + listOf("誰に宛てた記憶ですか。", "渡されましたか。") + tail
    } else {
        shared + listOf("誰と一緒でしたか。") + tail
    }
}
