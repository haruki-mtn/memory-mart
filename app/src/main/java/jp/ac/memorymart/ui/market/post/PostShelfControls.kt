package jp.ac.memorymart.ui.market.post

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.PackageMotif
import jp.ac.memorymart.domain.ShelfMotifs
import jp.ac.memorymart.ui.components.illustration.IllustrationState
import jp.ac.memorymart.ui.components.illustration.PackageIllustration
import jp.ac.memorymart.ui.shelf.chipRes
import jp.ac.memorymart.ui.shelf.popRes
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun PostShelves(
    category: MemoryCategory?,
    motif: PackageMotif?,
    onCategory: (MemoryCategory) -> Unit,
    onMotif: (PackageMotif) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
        DraftHeading(stringResource(R.string.post_shelf), required = true)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
            MemoryCategory.entries.chunked(2).forEach { shelves ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap),
                ) {
                    shelves.forEach { shelf ->
                        ShelfTile(shelf, shelf == category, { onCategory(shelf) }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
        if (category != null) {
            DraftHeading(stringResource(R.string.post_motif), required = true)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap),
            ) {
                ShelfMotifs.of(category).forEach { choice ->
                    MotifChip(category, choice.motif, choice.motif == motif) { onMotif(choice.motif) }
                }
            }
        }
    }
}

@Composable
private fun ShelfTile(shelf: MemoryCategory, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier.clip(shape)
            .background(if (selected) colors.secondary.copy(alpha = 0.18f) else colors.surfaceVariant)
            .border(1.dp, if (selected) colors.secondary else colors.outline, shape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PackageIllustration(
            shelf, ShelfMotifs.of(shelf).first().motif, IllustrationState.STOCKED,
            modifier = Modifier.size(width = 72.dp, height = 48.dp),
        )
        Text(stringResource(shelf.chipRes()), style = MaterialTheme.typography.labelLarge)
        Text(
            stringResource(shelf.popRes()),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun MotifChip(shelf: MemoryCategory, motif: PackageMotif, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.heightIn(min = PostFormStyle.touch).clip(CircleShape)
            .background(if (selected) colors.secondary.copy(alpha = 0.18f) else colors.surfaceVariant)
            .border(1.dp, if (selected) colors.secondary else colors.outline, CircleShape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        PackageIllustration(shelf, motif, IllustrationState.STOCKED, modifier = Modifier.size(36.dp))
        Text(stringResource(motif.labelRes()), style = MaterialTheme.typography.labelMedium)
    }
}

private fun PackageMotif.labelRes(): Int = when (this) {
    PackageMotif.ORANGE -> R.string.post_motif_orange
    PackageMotif.UMBRELLA -> R.string.post_motif_umbrella
    PackageMotif.CRESCENT_STAR -> R.string.post_motif_crescent
    PackageMotif.SNOWFLAKE -> R.string.post_motif_snow
    PackageMotif.FIREWORK -> R.string.post_motif_firework
    PackageMotif.TOAST -> R.string.post_motif_toast
    PackageMotif.BICYCLE -> R.string.post_motif_bicycle
    PackageMotif.BUNTING -> R.string.post_motif_bunting
    PackageMotif.TV -> R.string.post_motif_tv
    PackageMotif.BELL -> R.string.post_motif_bell
    PackageMotif.SPEECH_BUBBLE_EMPTY -> R.string.post_motif_bubble
    PackageMotif.POT -> R.string.post_motif_pot
    PackageMotif.KEY -> R.string.post_motif_key
    PackageMotif.MEDAL -> R.string.post_motif_medal
    PackageMotif.WATCH -> R.string.post_motif_watch
    PackageMotif.HOURGLASS -> R.string.post_motif_hourglass
    PackageMotif.ENVELOPE -> R.string.post_motif_envelope
    PackageMotif.SPROUT -> R.string.post_motif_sprout
    PackageMotif.HEART -> R.string.post_motif_heart
    PackageMotif.CAPSULE -> R.string.post_motif_capsule
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun ShelfTilePreview() {
    MemoryMartTheme { PostShelves(MemoryCategory.DRINK, PackageMotif.ORANGE, {}, {}) }
}

@Preview(showBackground = true)
@Composable
private fun MotifChipPreview() {
    MemoryMartTheme { MotifChip(MemoryCategory.DELIVERY, PackageMotif.ENVELOPE, true) {} }
}
