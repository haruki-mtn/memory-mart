package jp.ac.memorymart.domain.model

internal object DisplayName {
    const val maxLength = 12

    fun normalize(input: String): String? =
        input.trim().takeIf { it.isNotEmpty() && it.length <= maxLength && it.none(Char::isISOControl) }
}
