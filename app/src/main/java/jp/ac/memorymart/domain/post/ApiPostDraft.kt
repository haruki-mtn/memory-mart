package jp.ac.memorymart.domain.post

import java.io.File
import jp.ac.memorymart.domain.model.TagOption
import java.time.Year
import jp.ac.memorymart.domain.model.MemoryPhoto

internal enum class PostField(val limit: Int, val multiline: Boolean = false) {
    TITLE(20), SUMMARY(200, true),
}

internal enum class PostVisibility(val apiValue: String) { PUBLIC("public"), PRIVATE("private") }

internal data class PostSubmission(
    val price: Int,
    val title: String,
    val content: String,
    val year: Int?,
    val visibility: PostVisibility,
    val photo: File,
    val audio: File,
    val contentTag: TagOption? = null,
    val emotionTag: TagOption? = null,
)

internal data class ApiPostDraft(
    val fields: Map<PostField, String> = emptyMap(),
    val year: String = "",
    val price: String = "",
    val visibility: PostVisibility = PostVisibility.PUBLIC,
    val photo: MemoryPhoto? = null,
    val audio: File? = null,
    val contentTag: TagOption? = null,
    val emotionTag: TagOption? = null,
) {
    val hasInput get() = contentTag != null || emotionTag != null || fields.values.any { it.isNotEmpty() } || year.isNotEmpty() ||
        price.isNotEmpty() || visibility != PostVisibility.PUBLIC || photo != null || audio != null

    fun edit(field: PostField, value: String): ApiPostDraft {
        val text = if (field.multiline) value else value.replace(Regex("[\\r\\n]+"), " ")
        val length = text.codePointCount(0, text.length).coerceAtMost(field.limit)
        return copy(fields = fields + (field to text.substring(0, text.offsetByCodePoints(0, length))))
    }

    fun editYear(value: String) = copy(year = value.filter { it in '0'..'9' }.take(4))
}

internal object PostDraftValidator {
    const val FIRST_YEAR = 1900
    val currentYear get() = Year.now().value

    fun validYear(text: String): Boolean = text.isEmpty() ||
        (text.length == 4 && (text.toIntOrNull() ?: 0) in FIRST_YEAR..currentYear)

    fun parsePrice(text: String): Int? = when {
        text.isEmpty() -> 0
        text.any { it !in '0'..'9' } -> null
        else -> text.toIntOrNull()
    }

    fun submission(draft: ApiPostDraft): PostSubmission? {
        val photo = draft.photo?.localFile ?: return null
        val audio = draft.audio ?: return null
        val price = parsePrice(draft.price) ?: return null
        val title = draft.fields[PostField.TITLE].orEmpty().trim()
        val content = draft.fields[PostField.SUMMARY].orEmpty().trim()
        if (title.isEmpty() || !validYear(draft.year)) return null
        return PostSubmission(
            price, title, content,
            draft.year.toIntOrNull(), draft.visibility, photo, audio, draft.contentTag, draft.emotionTag,
        )
    }
}
