package jp.ac.memorymart.domain

import java.util.Locale

data class ReceiptLine(
    val label: String,
    val price: String,
)

/**
 * 画面とは別に、レシートの印字用文字列を組み立てる。
 * TODO: 会場でレシートを印刷するときは、[ReceiptDocument.printable] を渡す。
 */
data class ReceiptDocument(
    val brand: String,
    val dateLabel: String,
    val rule: String,
    val items: List<ReceiptLine>,
    val total: ReceiptLine,
    val closing: String,
    val printable: String,
)

object ReceiptFormatter {
    const val RULE = "----------------------------"
    private const val COLUMNS = 28

    fun build(
        titles: List<String>,
        year: Int,
        month: Int,
        day: Int,
        brand: String,
        totalLabel: String,
        price: String,
        closing: String,
    ): ReceiptDocument {
        val dateLabel = String.format(Locale.US, "%d.%02d.%02d", year, month, day)
        val items = titles.map { ReceiptLine(label = it, price = price) }
        val total = ReceiptLine(label = totalLabel, price = price)
        val printable = buildString {
            append(brand)
            append('\n')
            append(dateLabel)
            append('\n')
            append(RULE)
            append('\n')
            items.forEach { line ->
                append(pad(line))
                append('\n')
            }
            append(RULE)
            append('\n')
            append(pad(total))
            append('\n')
            append(RULE)
            append('\n')
            append(closing)
        }
        return ReceiptDocument(
            brand = brand,
            dateLabel = dateLabel,
            rule = RULE,
            items = items,
            total = total,
            closing = closing,
            printable = printable,
        )
    }

    private fun pad(line: ReceiptLine): String {
        val gap = COLUMNS - visualWidth(line.label) - visualWidth(line.price)
        return line.label + " ".repeat(gap.coerceAtLeast(1)) + line.price
    }

    private fun visualWidth(text: String): Int =
        text.sumOf { if (it.code > 0x7F) 2 else 1 }
}
