package jp.ac.memorymart.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.TimeAgo
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.domain.format.TimeAgoUnit
import jp.ac.memorymart.ui.components.MartButton
import jp.ac.memorymart.ui.components.rememberLightTick
import jp.ac.memorymart.ui.theme.LikeRed
import jp.ac.memorymart.ui.theme.MartDimens
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.home.ageLabel
import jp.ac.memorymart.ui.home.MarketPostCard
import jp.ac.memorymart.ui.home.SellerAvatar
import jp.ac.memorymart.ui.main.MarketGlyph
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.main.MarketStyle
import kotlinx.coroutines.delay

private val relatedCardWidth = 140.dp

@Composable
internal fun rememberMarketTime(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000)
        }
    }
    return now
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MarketPageBar(
    title: String,
    onBack: () -> Unit,
    backDescription: String = stringResource(R.string.auth_back),
    centered: Boolean = false,
    backEnabled: Boolean = true,
    navigationIcon: MarketIcon = MarketIcon.BACK,
) {
    val heading: @Composable () -> Unit = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    val backButton: @Composable () -> Unit = {
        IconButton(
            onClick = onBack,
            enabled = backEnabled,
            modifier = Modifier.semantics { contentDescription = backDescription },
        ) {
            MarketGlyph(navigationIcon, LocalContentColor.current)
        }
    }
    val colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    if (centered) {
        CenterAlignedTopAppBar(title = heading, navigationIcon = backButton, colors = colors)
    } else {
        TopAppBar(title = heading, navigationIcon = backButton, colors = colors)
    }
}

@Composable
internal fun MarketDetailInfo(post: MarketPost, category: String, age: TimeAgo) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.price_zero),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                category,
                modifier = Modifier.background(colors.secondary.copy(alpha = 0.12f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Text(
            stringResource(R.string.market_detail_info, post.likeCount, post.commentCount, ageLabel(age)),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
internal fun MarketDetailBar(
    post: MarketPost,
    liked: Boolean,
    onLike: () -> Unit,
    onComments: () -> Unit,
    onAsk: () -> Unit,
) {
    val commentsLabel = stringResource(R.string.market_view_comments)
    MarketPostActionBar(post, liked, onLike) {
        if (post.remote == null) DetailCountButton(
            icon = MarketIcon.COMMENT,
            count = post.commentCount,
            modifier = Modifier.clickable(role = Role.Button, onClick = onComments)
                .semantics { contentDescription = commentsLabel },
        )
        if (post.remote == null || post.memory.dialogue.isNotEmpty()) {
            MartButton(stringResource(R.string.detail_ask), onAsk, Modifier.weight(1f))
        }
    }
}

@Composable
internal fun MarketSoldOutBar(post: MarketPost, liked: Boolean, onLike: () -> Unit) {
    MarketPostActionBar(post, liked, onLike) {
        MartButton(stringResource(R.string.sold_out), {}, Modifier.weight(1f), enabled = false)
    }
}

@Composable
private fun MarketPostActionBar(
    post: MarketPost,
    liked: Boolean,
    onLike: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val likeLabel = stringResource(if (liked) R.string.market_unlike else R.string.market_like)
    val tick = rememberLightTick()
    Column(Modifier.background(colors.background).navigationBarsPadding()) {
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = MartDimens.screenHorizontal, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DetailCountButton(
                icon = MarketIcon.HEART,
                count = post.likeCount,
                modifier = Modifier.toggleable(
                    value = liked,
                    role = Role.Checkbox,
                    onValueChange = {
                        tick()
                        onLike()
                    },
                ).semantics { contentDescription = likeLabel },
                filled = liked,
            )
            actions()
        }
    }
}

@Composable
private fun DetailCountButton(icon: MarketIcon, count: Int, modifier: Modifier, filled: Boolean = false) {
    Column(
        modifier = modifier.sizeIn(minWidth = MarketStyle.minTouchTarget, minHeight = MarketStyle.minTouchTarget),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        MarketGlyph(
            icon, if (filled) LikeRed else MaterialTheme.colorScheme.onSurfaceVariant,
            size = 20.dp, filled = filled,
        )
        Text(count.toString(), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
internal fun MarketSellerName(seller: Seller) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (seller.isOfficial) stringResource(R.string.dialogue_speaker) else seller.displayName,
            modifier = Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (seller.isOfficial) {
            Text(
                stringResource(R.string.market_official),
                modifier = Modifier.background(colors.secondary.copy(alpha = 0.12f), CircleShape)
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun MarketSellerBlock(seller: Seller, onOpen: () -> Unit) {
    val description = stringResource(R.string.market_open_seller, seller.displayName)
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = description }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SellerAvatar(seller)
        Column(Modifier.weight(1f)) {
            MarketSellerName(seller)
            if (seller.bio.isNotBlank()) {
                Text(
                    seller.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        MarketGlyph(MarketIcon.CHEVRON, colors.onSurfaceVariant)
    }
}

@Composable
internal fun RelatedMarketRow(
    title: String,
    posts: List<MarketPost>,
    likedIds: Set<String>,
    nowMillis: Long,
    onOpen: (MarketPost) -> Unit,
    onLike: (String) -> Unit,
    onSeeAll: (() -> Unit)? = null,
) {
    if (posts.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            if (onSeeAll != null) {
                TextButton(onClick = onSeeAll, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
                    Text(stringResource(R.string.market_see_all))
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap)) {
            items(posts, key = { it.id }) { post ->
                MarketPostCard(
                    post, post.id in likedIds, TimeAgoFormatter.format(post.postedAtMillis, nowMillis),
                    onOpen = { onOpen(post) },
                    onToggleLike = { onLike(post.id) },
                    modifier = Modifier.width(relatedCardWidth),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketDetailInfoPreview() {
    MemoryMartTheme {
        val post = SamplePosts.create(SampleMemoryRepository, 0).first()
        MarketDetailInfo(post.copy(commentCount = 3), stringResource(R.string.market_category_drink), TimeAgo(TimeAgoUnit.HOUR, 2))
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketDetailBarPreview() {
    MemoryMartTheme {
        val post = SamplePosts.create(SampleMemoryRepository, 0).first()
        MarketDetailBar(post.copy(commentCount = 3), true, {}, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketSellerBlockPreview() {
    MemoryMartTheme {
        val seller = SamplePosts.create(SampleMemoryRepository, 0).first { it.seller.isOfficial }.seller
        MarketSellerBlock(seller) {}
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun RelatedMarketRowPreview() {
    MemoryMartTheme {
        val posts = SamplePosts.create(SampleMemoryRepository, 0).take(4)
        RelatedMarketRow(stringResource(R.string.market_same_category), posts, emptySet(), 0, {}, {})
    }
}
