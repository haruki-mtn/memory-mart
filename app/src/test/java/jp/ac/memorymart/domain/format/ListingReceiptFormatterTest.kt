package jp.ac.memorymart.domain.format

import java.time.Instant
import java.time.ZoneId
import jp.ac.memorymart.domain.model.DeliveryInfo
import jp.ac.memorymart.domain.model.DeliveryStatus
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.ListingReceipt
import jp.ac.memorymart.domain.format.ListingReceiptFormatter
import jp.ac.memorymart.domain.format.ListingReceiptText
import jp.ac.memorymart.domain.format.MemoryLabelFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ListingReceiptFormatterTest {
    private val post = MarketPost(
        id = "test",
        seller = SamplePosts.currentSeller.copy(displayName = ""),
        memory = SampleMemories.all.first { it.id == SampleMemories.ID_SUMMER_SEA },
        likeCount = 0,
        commentCount = 0,
        postedAtMillis = Instant.parse("2024-02-28T18:07:00Z").toEpochMilli(),
    )

    @Test
    fun receiptKeepsTheRecordNumberAndLocalLeapDay() {
        val slip = slipFor(post)
        val fields = slip.fields.associate { it.label to it.value }
        assertEquals(post.memory.recordNo, slip.number)
        assertEquals("2126.02.29", slip.stampDate)
        assertEquals("2126.02.29 03:07", fields["受付日時"])
        assertEquals("あなた", fields["出品者"])
        assertEquals(post.memory.title, fields["品名"])
        assertEquals("¥0", fields["価格"])
        assertEquals(MemoryLabelFormatter.contentVolumeText(post.memory), fields["内容量"])
        assertEquals("${post.memory.photos.size}枚", fields["写真"])
    }

    @Test
    fun photosAreCountedAndDeliveryFieldsAreOmitted() {
        val memory = post.memory.copy(photos = emptyList())
        val fields = slipFor(post.copy(memory = memory)).fields.associate { it.label to it.value }
        assertFalse("写真" in fields)
        val thumbnailOnly = post.copy(memory = memory, thumbnail = post.memory.photos.first())
        val thumbnailFields = slipFor(thumbnailOnly).fields.associate { it.label to it.value }
        assertEquals("1枚", thumbnailFields["写真"])
        val delivery = memory.copy(
            category = MemoryCategory.DELIVERY,
            delivery = DeliveryInfo("未来の自分", DeliveryStatus.IN_TRANSIT),
        )
        val deliveryFields = slipFor(post.copy(memory = delivery)).fields.associate { it.label to it.value }
        assertFalse("お届け先" in deliveryFields)
        assertFalse("手渡し" in deliveryFields)
        assertFalse("配達予定日" in deliveryFields)
    }

    @Test
    fun receiptPreservesTheBodyAndItsPercentSigns() {
        val memory = post.memory.copy(title = "題名", summary = "100%の一日")
        assertEquals("「題名\n100%の一日」", slipFor(post.copy(memory = memory)).quotedBody)
    }

    private fun slipFor(post: MarketPost): ListingReceipt = ListingReceiptFormatter.build(
        post = post,
        year = 2126,
        zone = ZoneId.of("Asia/Tokyo"),
        text = ListingReceiptText(
            numberLabel = "伝票番号", dateLabel = "受付日時", itemLabel = "品名", shelfLabel = "棚",
            shelfName = "記憶の飲み物", sellerLabel = "出品者", fallbackSeller = "あなた",
            photoLabel = "写真", photoCount = "%1\$d枚", priceLabel = "価格", price = "¥0",
            storeLabel = "受付店", store = "MEMORY MART", countLabel = "出品した記憶", count = "1件",
            volumeLabel = "内容量", bodyQuote = "「%1\$s」",
        ),
    )
}

