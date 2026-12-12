package jp.ac.memorymart.domain.format

import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import jp.ac.memorymart.domain.model.MarketPost

internal data class ListingReceiptText(
    val numberLabel: String,
    val dateLabel: String,
    val itemLabel: String,
    val shelfLabel: String,
    val shelfName: String,
    val sellerLabel: String,
    val fallbackSeller: String,
    val photoLabel: String,
    val photoCount: String,
    val priceLabel: String,
    val price: String,
    val storeLabel: String,
    val store: String,
    val countLabel: String,
    val count: String,
    val volumeLabel: String,
    val bodyQuote: String,
)

internal data class ListingReceiptField(val label: String, val value: String, val isTitle: Boolean = false)

internal data class ListingReceipt(
    val number: String,
    val stampDate: String,
    val fields: List<ListingReceiptField>,
    val quotedBody: String?,
)

internal object ListingReceiptFormatter {
    const val DEFAULT_YEAR = 2126

    fun build(
        post: MarketPost,
        year: Int,
        text: ListingReceiptText,
        zone: ZoneId = ZoneId.systemDefault(),
    ): ListingReceipt {
        val memory = post.memory
        val posted = Instant.ofEpochMilli(post.postedAtMillis).atZone(zone)
        val date = formatDate(year, posted.monthValue, posted.dayOfMonth)
        val time = String.format(Locale.US, "%02d:%02d", posted.hour, posted.minute)
        val body = listOf(memory.title, memory.summary).filter(String::isNotBlank).joinToString("\n")
        val photoCount = if (post.remote?.hasPhoto == true) 1
            else memory.photos.size + if (post.thumbnail != null) 1 else 0
        val fields = buildList {
            add(ListingReceiptField(text.numberLabel, memory.recordNo))
            add(ListingReceiptField(text.dateLabel, "$date $time"))
            add(ListingReceiptField(text.itemLabel, memory.title, isTitle = true))
            add(ListingReceiptField(text.shelfLabel, text.shelfName))
            add(ListingReceiptField(text.sellerLabel, post.seller.displayName.ifBlank { text.fallbackSeller }))
            if (photoCount > 0) {
                val count = String.format(Locale.JAPAN, text.photoCount, photoCount)
                add(ListingReceiptField(text.photoLabel, count))
            }
            add(ListingReceiptField(text.priceLabel, text.price))
            add(ListingReceiptField(text.storeLabel, text.store))
            add(ListingReceiptField(text.countLabel, text.count))
            add(ListingReceiptField(text.volumeLabel, MemoryLabelFormatter.contentVolumeText(memory)))
        }
        return ListingReceipt(
            number = memory.recordNo,
            stampDate = date,
            fields = fields,
            quotedBody = body.takeIf(String::isNotBlank)?.let { text.bodyQuote.replace("%1\$s", it) },
        )
    }

    private fun formatDate(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%d.%02d.%02d", year, month, day)
}
