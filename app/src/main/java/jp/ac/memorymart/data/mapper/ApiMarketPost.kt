package jp.ac.memorymart.data.mapper

import jp.ac.memorymart.data.api.Category
import jp.ac.memorymart.data.api.Memory as ApiMemory
import jp.ac.memorymart.domain.model.DialogueEntry
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.RemotePostInfo
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.domain.format.RecordNumbers
import jp.ac.memorymart.domain.format.ShelfMotifs
import java.time.Instant
import java.time.Year
import java.time.ZoneId
import java.time.format.DateTimeParseException

internal fun resolveApiShelf(vararg values: String?): MemoryCategory? =
    values.firstNotNullOfOrNull { raw ->
        when (raw?.trim()?.removePrefix("記憶の")?.uppercase()) {
            "DRINK", "飲み物" -> MemoryCategory.DRINK
            "SNACK", "スナック" -> MemoryCategory.SNACK
            "CAN", "缶詰" -> MemoryCategory.CAN
            "DELIVERY", "お届け物" -> MemoryCategory.DELIVERY
            else -> null
        }
    }

internal data class ApiPostLabels(
    val someone: String,
    val you: String,
    val questionYear: String,
    val questionEmotion: String,
    val answerYear: String,
    val answerEmotion: String,
)

internal fun ApiMemory.toMarketPost(
    categories: List<Category>,
    me: Seller,
    labels: ApiPostLabels,
    revision: Long,
): MarketPost {
    val catalogName = categories.firstOrNull { it.categoryId.equals(categoryId, ignoreCase = true) }
        ?.name?.takeIf { it.isNotBlank() }
    val categoryName = categoryName?.takeIf { it.isNotBlank() } ?: catalogName
    val shelf = resolveApiShelf(categoryId, categoryName, catalogName)
    // The existing illustration takes a shelf even when the server category is unknown.
    val artwork = shelf ?: MemoryCategory.CAN
    val motifs = ShelfMotifs.of(artwork)
    val motif = motifs[Math.floorMod(memoryId.hashCode(), motifs.size)].motif
    val seller = if (isMine) me.copy(displayName = labels.you) else Seller("", labels.someone, "")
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
            id = memoryId, category = artwork, motif = motif, title = title,
            recordNo = RecordNumbers.from(receiptYear, memoryId), recorderProfile = seller.displayName, place = "",
            tags = emptyList(), recordedAt = "", summary = content, background = "",
            ingredients = emptyList(), containsNote = "", photos = emptyList(),
            audioCaption = null, dialogue = dialogue,
        ),
        likeCount = 0,
        commentCount = 0,
        postedAtMillis = createdAtMillis ?: Long.MIN_VALUE,
        remote = RemotePostInfo(
            shelf, categoryName, recordedYear, emotionContext, hasPhoto, hasAudio, revision,
            isMine = isMine, isPrivate = visibility == "private",
        ),
    )
}
