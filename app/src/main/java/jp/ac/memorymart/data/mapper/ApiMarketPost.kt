package jp.ac.memorymart.data.mapper

import jp.ac.memorymart.data.api.Memory as ApiMemory
import jp.ac.memorymart.domain.model.DialogueEntry
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.domain.model.RemotePostInfo
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.domain.format.RecordNumbers
import java.time.Instant
import java.time.Year
import java.time.ZoneId
import java.time.format.DateTimeParseException

internal data class ApiPostLabels(
    val someone: String,
    val you: String,
    val questionYear: String,
    val questionEmotion: String,
    val answerYear: String,
    val answerEmotion: String,
)

internal fun ApiMemory.toMarketPost(
    me: Seller,
    labels: ApiPostLabels,
    revision: Long,
): MarketPost {
    val motifs = PackageMotif.entries
    val motif = motifs[Math.floorMod(memoryId.hashCode(), motifs.size)]
    val seller = if (isMine) me.copy(displayName = labels.you) else Seller(userId.orEmpty(), labels.someone, "")
    val dialogue = buildList {
        recordedYear?.let { add(DialogueEntry(labels.questionYear, labels.answerYear.format(it), true)) }
        emotionContext.takeIf { it.isNotBlank() }?.let {
            add(DialogueEntry(labels.questionEmotion, labels.answerEmotion.format(it), true))
        }
    }
    val createdAtMillis = try {
        createdAt?.let { Instant.parse(it).toEpochMilli() }
    } catch (_: DateTimeParseException) {
        null
    } catch (_: ArithmeticException) {
        null
    }
    val receiptYear = recordedYear
        ?: createdAtMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).year }
        ?: Year.now().value
    return MarketPost(
        id = memoryId,
        seller = seller,
        memory = Memory(
            id = memoryId, motif = motif, title = title,
            recordNo = RecordNumbers.from(receiptYear, memoryId), recorderProfile = seller.displayName, place = "",
            tags = emptyList(), recordedAt = "", summary = content, background = "",
            ingredients = emptyList(), containsNote = "", photos = emptyList(),
            audioCaption = null, dialogue = dialogue,
        ),
        likeCount = 0,
        commentCount = 0,
        postedAtMillis = createdAtMillis ?: Long.MIN_VALUE,
        remote = RemotePostInfo(
            userId, price, recordedYear, emotionContext, hasPhoto, hasAudio, revision,
            isMine = isMine, isPrivate = visibility == "private",
        ),
    )
}
