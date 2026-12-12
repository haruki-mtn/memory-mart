package jp.ac.memorymart.ui.components.illustration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.ui.theme.MemoryMartTheme

private data class ArtSlot(
    val title: String,
    val category: MemoryCategory,
    val motif: PackageMotif?,
    val state: IllustrationState = IllustrationState.STOCKED,
)

private val drinks = listOf(
    ArtSlot("夏の海", MemoryCategory.DRINK, PackageMotif.ORANGE),
    ArtSlot("雨上がりの匂い", MemoryCategory.DRINK, PackageMotif.UMBRELLA),
    ArtSlot("夜更けの静けさ", MemoryCategory.DRINK, PackageMotif.CRESCENT_STAR),
    ArtSlot("初雪の朝", MemoryCategory.DRINK, PackageMotif.SNOWFLAKE),
    ArtSlot("花火の夜", MemoryCategory.DRINK, PackageMotif.FIREWORK),
)

private val snacks = listOf(
    ArtSlot("日曜日の朝", MemoryCategory.SNACK, PackageMotif.TOAST),
    ArtSlot("放課後の帰り道", MemoryCategory.SNACK, PackageMotif.BICYCLE),
    ArtSlot("文化祭の前夜", MemoryCategory.SNACK, PackageMotif.BUNTING),
    ArtSlot("夜のリビング", MemoryCategory.SNACK, PackageMotif.TV),
    ArtSlot("昼休みの教室", MemoryCategory.SNACK, PackageMotif.BELL),
)

private val cans = listOf(
    ArtSlot("言えなかった言葉", MemoryCategory.CAN, PackageMotif.SPEECH_BUBBLE_EMPTY),
    ArtSlot("祖母のレシピ", MemoryCategory.CAN, PackageMotif.POT),
    ArtSlot("初めての一人暮らし", MemoryCategory.CAN, PackageMotif.KEY),
    ArtSlot("最後の試合", MemoryCategory.CAN, PackageMotif.MEDAL),
    ArtSlot("父の腕時計", MemoryCategory.CAN, PackageMotif.WATCH),
)

private val deliveries = listOf(
    ArtSlot("100年後のあなたへ", MemoryCategory.DELIVERY, PackageMotif.HOURGLASS),
    ArtSlot("出せなかった手紙", MemoryCategory.DELIVERY, PackageMotif.ENVELOPE),
    ArtSlot("生まれてくる子へ", MemoryCategory.DELIVERY, PackageMotif.SPROUT),
    ArtSlot("両親へのありがとう", MemoryCategory.DELIVERY, PackageMotif.HEART),
    ArtSlot("十年後の自分へ", MemoryCategory.DELIVERY, PackageMotif.CAPSULE),
)

private val newMarks = listOf(
    ArtSlot("雪の結晶", MemoryCategory.DRINK, PackageMotif.SNOWFLAKE),
    ArtSlot("花火", MemoryCategory.DRINK, PackageMotif.FIREWORK),
    ArtSlot("自転車", MemoryCategory.SNACK, PackageMotif.BICYCLE),
    ArtSlot("テレビ", MemoryCategory.SNACK, PackageMotif.TV),
    ArtSlot("ベル", MemoryCategory.SNACK, PackageMotif.BELL),
    ArtSlot("メダル", MemoryCategory.CAN, PackageMotif.MEDAL),
    ArtSlot("腕時計", MemoryCategory.CAN, PackageMotif.WATCH),
    ArtSlot("ハート", MemoryCategory.DELIVERY, PackageMotif.HEART),
    ArtSlot("タイムカプセル", MemoryCategory.DELIVERY, PackageMotif.CAPSULE),
)

@Composable
private fun ArtCanvas(slot: ArtSlot, modifier: Modifier = Modifier) {
    PackageIllustration(
        category = slot.category,
        motif = slot.motif,
        state = slot.state,
        modifier = modifier,
    )
}

@Composable
private fun LargeArt(slot: ArtSlot) {
    MemoryMartTheme {
        ArtCanvas(slot, Modifier.fillMaxSize())
    }
}

@Composable
private fun CompareRow(slots: List<ArtSlot>) {
    MemoryMartTheme {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            slots.forEach { slot ->
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ArtCanvas(
                        slot,
                        Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                    Text(
                        text = slot.title,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 300, heightDp = 400, name = "ベース：ガラス瓶")
@Composable
private fun PreviewGlassBottleBase() {
    LargeArt(drinks[0])
}

@Preview(showBackground = true, widthDp = 300, heightDp = 400, name = "ベース：ピローパウチ")
@Composable
private fun PreviewSnackPouchBase() {
    LargeArt(snacks[0])
}

@Preview(showBackground = true, widthDp = 300, heightDp = 400, name = "ベース：スープ缶")
@Composable
private fun PreviewCanTinBase() {
    LargeArt(cans[2])
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 420, name = "比較：飲み物")
@Composable
private fun PreviewDrinkCompare() {
    CompareRow(drinks)
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 420, name = "比較：スナック")
@Composable
private fun PreviewSnackCompare() {
    CompareRow(snacks)
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 420, name = "比較：缶詰")
@Composable
private fun PreviewCanCompare() {
    CompareRow(cans)
}

@Preview(showBackground = true, widthDp = 1100, heightDp = 420, name = "比較：お届け物")
@Composable
private fun PreviewDeliveryCompare() {
    CompareRow(deliveries)
}

@Preview(showBackground = true, widthDp = 780, heightDp = 860, name = "棚サイズ 20点")
@Composable
private fun PreviewShelfGrid() {
    val rows = listOf(drinks, snacks, cans, deliveries)
    MemoryMartTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { slot ->
                        Column(modifier = Modifier.width(140.dp)) {
                            ArtCanvas(
                                slot,
                                Modifier
                                    .width(140.dp)
                                    .height(168.dp),
                            )
                            Text(
                                text = slot.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 960, heightDp = 1020, name = "新しい図案9個")
@Composable
private fun PreviewNewMarks() {
    MemoryMartTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            newMarks.chunked(3).forEach { row ->
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { slot ->
                        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            ArtCanvas(
                                slot,
                                Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            )
                            Text(
                                text = slot.title,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 640, heightDp = 350, name = "ヒーロー：缶詰")
@Composable
private fun PreviewCanHero() {
    LargeArt(cans[1])
}

@Preview(showBackground = true, widthDp = 880, heightDp = 320, name = "大きさ比較：4棚")
@Composable
private fun PreviewProportions() {
    val slots = listOf(
        deliveries[0],
        drinks[0],
        snacks[0],
        cans[0],
    )
    MemoryMartTheme {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            slots.forEach { slot ->
                ArtCanvas(
                    slot,
                    Modifier
                        .weight(1f)
                        .fillMaxSize(),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 640, heightDp = 420, name = "SOLD OUT 2種")
@Composable
private fun PreviewSoldOutArts() {
    MemoryMartTheme {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SampleMemories.soldOutItems.forEach { item ->
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    PackageIllustration(
                        category = item.category,
                        motif = null,
                        state = IllustrationState.SOLD_OUT,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
