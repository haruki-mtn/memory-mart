package jp.ac.memorymart.domain.format

internal object CommentText {
    const val MAX_LENGTH = 100
    const val COUNTER_REMAINING = 20

    fun length(text: String): Int = text.codePointCount(0, text.length)

    fun forSubmission(text: String): String? =
        text.trim().takeIf { it.isNotEmpty() && length(text) <= MAX_LENGTH }
}
