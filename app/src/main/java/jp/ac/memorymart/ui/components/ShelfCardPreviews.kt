package jp.ac.memorymart.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.ui.theme.MemoryMartTheme

private fun memory(id: String): Memory = SampleMemories.all.first { it.id == id }

private val shelfCardSamples = listOf(
    memory(SampleMemories.ID_SUMMER_SEA),
    memory(SampleMemories.ID_WAY_HOME),
    memory(SampleMemories.ID_ALONE),
    memory(SampleMemories.ID_TO_FUTURE),
)

@Composable
private fun ShelfCardPreview(memory: Memory, seen: Boolean = false, showGuides: Boolean = false) {
    MemoryMartTheme {
        MemoryPackageCard(
            title = memory.title,
            recordNo = memory.recordNo,
            priceLabel = stringResource(R.string.price_zero),
            seenLabel = stringResource(R.string.shelf_seen),
            seen = seen,
            category = memory.category,
            motif = memory.motif,
            onClick = {},
            showGuides = showGuides,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true, widthDp = 200, heightDp = 360, name = "棚カード：飲み物")
@Composable
private fun ShelfCardDrinkPreview() {
    ShelfCardPreview(shelfCardSamples[0], seen = true)
}

@Preview(showBackground = true, widthDp = 200, heightDp = 360, name = "棚カード：スナック")
@Composable
private fun ShelfCardSnackPreview() {
    ShelfCardPreview(shelfCardSamples[1])
}

@Preview(showBackground = true, widthDp = 200, heightDp = 360, name = "棚カード：缶詰")
@Composable
private fun ShelfCardCanPreview() {
    ShelfCardPreview(shelfCardSamples[2])
}

@Preview(showBackground = true, widthDp = 200, heightDp = 360, name = "棚カード：お届け物")
@Composable
private fun ShelfCardDeliveryPreview() {
    ShelfCardPreview(shelfCardSamples[3])
}

@Preview(showBackground = true, widthDp = 200, heightDp = 360, name = "棚カード：SOLD OUT")
@Composable
private fun ShelfCardSoldOutPreview() {
    val item = SampleMemories.soldOutItems.first { it.id == SampleMemories.ID_SOLD_OUT_GRANDFATHER }
    MemoryMartTheme {
        SoldOutPackageCard(
            title = item.title,
            soldOutLabel = stringResource(R.string.sold_out),
            category = item.category,
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true, widthDp = 880, heightDp = 380, name = "棚カード：4棚")
@Composable
private fun ShelfCardRowPreview() {
    MemoryMartTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            shelfCardSamples.forEachIndexed { index, memory ->
                MemoryPackageCard(
                    title = memory.title,
                    recordNo = memory.recordNo,
                    priceLabel = stringResource(R.string.price_zero),
                    seenLabel = stringResource(R.string.shelf_seen),
                    seen = index == 0,
                    category = memory.category,
                    motif = memory.motif,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 880, heightDp = 380, name = "棚カード：ガイド")
@Composable
private fun ShelfCardGuidePreview() {
    MemoryMartTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            shelfCardSamples.forEach { memory ->
                MemoryPackageCard(
                    title = memory.title,
                    recordNo = memory.recordNo,
                    priceLabel = stringResource(R.string.price_zero),
                    seenLabel = stringResource(R.string.shelf_seen),
                    seen = false,
                    category = memory.category,
                    motif = memory.motif,
                    onClick = {},
                    showGuides = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
