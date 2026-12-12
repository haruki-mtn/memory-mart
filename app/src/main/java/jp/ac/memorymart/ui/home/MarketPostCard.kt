package jp.ac.memorymart.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.TimeAgo
import jp.ac.memorymart.domain.format.TimeAgoUnit
import jp.ac.memorymart.ui.components.MarketPhoto
import jp.ac.memorymart.ui.components.MarketPostImages
import jp.ac.memorymart.ui.components.ShelfCardStyle
import jp.ac.memorymart.ui.components.illustration.IllustrationState
import jp.ac.memorymart.ui.components.illustration.PackageIllustration
import jp.ac.memorymart.ui.components.rememberLightTick
import jp.ac.memorymart.ui.theme.LikeRed
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.main.MarketGlyph
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.main.MarketStyle

@Composable
internal fun MarketPostCard(
    post: MarketPost,
    liked: Boolean,
    age: TimeAgo,
    onOpen: () -> Unit,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier,
    hapticFeedback: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(MarketStyle.artCorner)
    val remotePhoto = post.remote?.hasPhoto == true
    var visible by remember(post.id, post.remote?.sessionRevision) { mutableStateOf(false) }
    val visibility = if (remotePhoto) Modifier.onVisibilityChanged(minFractionVisible = 0f) { visible = it } else Modifier
    Column(
        modifier = modifier.fillMaxWidth().clip(shape).clickable(role = Role.Button, onClick = onOpen),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(shape)
                .background(colors.secondary.copy(alpha = MarketStyle.artTint)).then(visibility),
            contentAlignment = Alignment.Center,
        ) {
            if (!remotePhoto || visible) MarketCardArtwork(post) else MarketPostIllustration(post)
            if (post.isSoldOut) SoldOutRibbon(Modifier.align(Alignment.TopStart))
            Text(
                text = stringResource(R.string.price_zero),
                modifier = Modifier.align(Alignment.BottomStart).padding(7.dp)
                    .background(colors.onSurface.copy(alpha = 0.82f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = colors.surface,
            )
            LikePill(
                count = post.likeCount,
                liked = liked,
                onToggle = onToggleLike,
                modifier = Modifier.align(Alignment.BottomEnd),
                hapticFeedback = hapticFeedback,
            )
        }
        Text(
            text = post.memory.title,
            modifier = Modifier.padding(horizontal = 2.dp),
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = post.seller.displayName,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (post.postedAtMillis != Long.MIN_VALUE) Text(
                text = stringResource(R.string.market_post_age, ageLabel(age)),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
            )
        }
        val categoryName = post.remote?.categoryName
        if (post.remote?.isPrivate == true) {
            Text(
                stringResource(R.string.post_private),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        if (post.remote?.shelf == null && !categoryName.isNullOrBlank()) {
            Text(categoryName, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun BoxScope.MarketCardArtwork(post: MarketPost) {
    MarketPostImages(post, includeOtherPhotos = false) { images, onError ->
        val photo = images.firstOrNull()
        if (photo == null) {
            MarketPostIllustration(post)
        } else {
            MarketPhoto(photo, Modifier.matchParentSize(), onError = { onError(photo) }) {
                MarketPostIllustration(post)
            }
        }
    }
}

@Composable
internal fun MarketPostIllustration(post: MarketPost) {
    PackageIllustration(
        category = post.memory.category,
        motif = post.memory.motif.takeUnless { post.isSoldOut },
        state = if (post.isSoldOut) IllustrationState.SOLD_OUT else IllustrationState.STOCKED,
        modifier = Modifier.padding(MarketStyle.artworkPadding)
            .widthIn(max = MarketStyle.artMaxWidth).fillMaxWidth(),
        viewportTop = ShelfCardStyle.viewportTop,
        viewportBottom = ShelfCardStyle.viewportBottom,
        deliveryScale = ShelfCardStyle.deliveryScale,
        deliveryPivotX = ShelfCardStyle.deliveryPivotX,
        deliveryPivotY = ShelfCardStyle.deliveryPivotY,
    )
}

@Composable
private fun LikePill(count: Int, liked: Boolean, onToggle: () -> Unit, modifier: Modifier, hapticFeedback: Boolean) {
    val colors = MaterialTheme.colorScheme
    val tick = rememberLightTick()
    val description = stringResource(if (liked) R.string.market_unlike else R.string.market_like)
    Box(
        modifier = modifier.sizeIn(
            minWidth = MarketStyle.minTouchTarget,
            minHeight = MarketStyle.minTouchTarget,
        ).toggleable(
            value = liked,
            role = Role.Checkbox,
            onValueChange = {
                if (hapticFeedback) tick()
                onToggle()
            },
        ).semantics { contentDescription = description },
        contentAlignment = Alignment.BottomEnd,
    ) {
        Row(
            modifier = Modifier.padding(7.dp).background(colors.surface, CircleShape)
                .padding(horizontal = 7.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MarketGlyph(
                MarketIcon.HEART, if (liked) LikeRed else colors.onSurfaceVariant,
                size = 14.dp, filled = liked,
            )
            Text(count.toString(), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun SoldOutRibbon(modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = stringResource(R.string.sold_out),
        modifier = modifier.offset(x = (-22).dp, y = 13.dp).rotate(-36f).width(116.dp)
            .background(colors.onSurface).padding(vertical = 3.dp),
        color = colors.surface,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelSmall,
    )
}

@Composable
internal fun SellerAvatar(seller: Seller, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier.size(size).background(
            colors.secondary.copy(alpha = if (seller.isOfficial) 0.22f else 0.12f),
            CircleShape,
        ).semantics { contentDescription = seller.displayName },
        contentAlignment = Alignment.Center,
    ) {
        val style = if (size > 32.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelMedium
        Text(seller.displayName.take(1), style = style)
    }
}

@Composable
internal fun ageLabel(age: TimeAgo): String = when (age.unit) {
    TimeAgoUnit.NOW -> stringResource(R.string.market_age_now)
    TimeAgoUnit.MINUTE -> stringResource(R.string.market_age_minutes, age.count)
    TimeAgoUnit.HOUR -> stringResource(R.string.market_age_hours, age.count)
    TimeAgoUnit.DAY -> stringResource(R.string.market_age_days, age.count)
    TimeAgoUnit.WEEK -> stringResource(R.string.market_age_weeks, age.count)
    TimeAgoUnit.DATE -> age.date
}

@Preview(showBackground = true, widthDp = 168, name = "フィードカード")
@Composable
private fun MarketPostCardPreview() {
    MemoryMartTheme {
        val post = SamplePosts.create(SampleMemoryRepository, 0).first()
        MarketPostCard(post, true, TimeAgo(TimeAgoUnit.HOUR, 2), {}, {})
    }
}

@Preview(showBackground = true, widthDp = 168, name = "SOLD OUT カード")
@Composable
private fun SoldOutPostCardPreview() {
    MemoryMartTheme {
        val post = SamplePosts.create(SampleMemoryRepository, 0).first { it.isSoldOut }
        MarketPostCard(post, false, TimeAgo(TimeAgoUnit.DAY, 1), {}, {})
    }
}

@Preview(showBackground = true, name = "投稿者のアイコン")
@Composable
private fun SellerAvatarPreview() {
    MemoryMartTheme {
        val seller = SamplePosts.create(SampleMemoryRepository, 0).first().seller
        SellerAvatar(seller)
    }
}
