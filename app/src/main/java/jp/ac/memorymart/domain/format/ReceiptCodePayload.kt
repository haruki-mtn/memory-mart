package jp.ac.memorymart.domain.format

internal object ReceiptCodePayload {
    private const val PREFIX = "memorymart://receipt?v=1&no="
    private val receiptNumber = Regex("[A-Za-z0-9._~-]+")

    fun build(number: String): String {
        require(receiptNumber.matches(number))
        return PREFIX + number
    }

    fun parse(payload: String): String? {
        if (!payload.startsWith(PREFIX)) return null
        return payload.removePrefix(PREFIX).takeIf(receiptNumber::matches)
    }
}
