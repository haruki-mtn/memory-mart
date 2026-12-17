package jp.ac.memorymart.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.domain.model.PackageShape
import jp.ac.memorymart.domain.model.PackageMotif
import jp.ac.memorymart.ui.components.illustration.IllustrationState
import jp.ac.memorymart.ui.components.illustration.PackageIllustration
import jp.ac.memorymart.ui.theme.MartDimens

@Composable
fun MemoryPackageCard(
    title: String,
    recordNo: String,
    priceLabel: String,
    seenLabel: String,
    seen: Boolean,
    packageShape: PackageShape,
    motif: PackageMotif,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showGuides: Boolean = false,
    emphasized: Boolean = false,
) {
    val shape = RoundedCornerShape(MartDimens.corner)
    val tick = rememberLightTick()
    val borderColor by animateColorAsState(
        targetValue = if (emphasized) {
            MaterialTheme.colorScheme.secondary
        } else {
            MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = 500),
        label = "shelfFocus",
    )
    Surface(
        onClick = {
            tick()
            onClick()
        },
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = ShelfCardStyle.contentPaddingHorizontal.dp,
                vertical = ShelfCardStyle.contentPaddingVertical.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(ShelfCardStyle.contentGap.dp),
        ) {
            ShelfCardIllustration(
                packageShape = packageShape,
                motif = motif,
                state = IllustrationState.STOCKED,
                showGuides = showGuides,
            )
            Column(
                modifier = Modifier.height(shelfCardTextBlockHeight()),
                verticalArrangement = Arrangement.spacedBy(ShelfCardStyle.contentGap.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    minLines = ShelfCardStyle.titleLines,
                    maxLines = ShelfCardStyle.titleLines,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = priceLabel, style = MaterialTheme.typography.bodyMedium)
                    if (seen) {
                        Text(
                            text = "✓  $seenLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Text(
                    text = recordNo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun SoldOutPackageCard(
    title: String,
    soldOutLabel: String,
    packageShape: PackageShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showGuides: Boolean = false,
) {
    val shape = RoundedCornerShape(MartDimens.corner)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .dashedRoundBorder(
                color = MaterialTheme.colorScheme.outline,
                cornerRadius = MartDimens.corner,
            )
            .padding(
                horizontal = ShelfCardStyle.contentPaddingHorizontal.dp,
                vertical = ShelfCardStyle.contentPaddingVertical.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(ShelfCardStyle.contentGap.dp),
    ) {
        ShelfCardIllustration(
            packageShape = packageShape,
            motif = null,
            state = IllustrationState.SOLD_OUT,
            showGuides = showGuides,
        )
        Column(
            modifier = Modifier.height(shelfCardTextBlockHeight()),
            verticalArrangement = Arrangement.spacedBy(ShelfCardStyle.contentGap.dp),
        ) {
            Text(
                text = soldOutLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Light,
                letterSpacing = 1.sp,
                maxLines = 1,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = ShelfCardStyle.titleLines,
                maxLines = ShelfCardStyle.titleLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ShelfCardIllustration(
    packageShape: PackageShape,
    motif: PackageMotif?,
    state: IllustrationState,
    showGuides: Boolean,
) {
    PackageIllustration(
        packageShape = packageShape,
        motif = motif,
        state = state,
        modifier = Modifier.fillMaxWidth(),
        viewportTop = ShelfCardStyle.viewportTop,
        viewportBottom = ShelfCardStyle.viewportBottom,
        deliveryScale = ShelfCardStyle.deliveryScale,
        deliveryPivotX = ShelfCardStyle.deliveryPivotX,
        deliveryPivotY = ShelfCardStyle.deliveryPivotY,
        showGuides = showGuides,
    )
}
