package jp.ac.memorymart.ui.soldout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.domain.relatedMarketPosts
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.home.MarketPostIllustration
import jp.ac.memorymart.ui.detail.MarketSellerBlock
import jp.ac.memorymart.ui.detail.MarketSoldOutBar
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.detail.RelatedMarketRow
import jp.ac.memorymart.ui.home.SoldOutRibbon
import jp.ac.memorymart.ui.home.ageLabel
import jp.ac.memorymart.ui.theme.MartDimens
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun SoldOutScreen(
    post: MarketPost,
    relatedPosts: List<MarketPost>,
    likedIds: Set<String>,
    nowMillis: Long,
    onBack: () -> Unit,
    onOpenSeller: () -> Unit,
    onOpenPost: (MarketPost) -> Unit,
    onLike: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val title = post.memory.title
    Scaffold(
        containerColor = colors.background,
        topBar = { MarketPageBar(title, onBack, centered = true) },
        bottomBar = { MarketSoldOutBar(post, post.id in likedIds) { onLike(post.id) } },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).clipToBounds()
                    .background(colors.secondary.copy(alpha = MarketStyle.artTint)),
                contentAlignment = Alignment.Center,
            ) {
                MarketPostIllustration(post)
                SoldOutRibbon(Modifier.align(Alignment.TopStart))
            }
            Column(
                Modifier.fillMaxWidth().padding(horizontal = MartDimens.screenHorizontal)
                    .padding(top = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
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
                            stringResource(R.string.sold_out),
                            Modifier.border(1.dp, colors.outline, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        stringResource(
                            R.string.market_sold_out_info,
                            post.likeCount,
                            ageLabel(TimeAgoFormatter.format(post.postedAtMillis, nowMillis)),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    stringResource(R.string.sold_out_message),
                    Modifier.fillMaxWidth().background(colors.surfaceVariant, MaterialTheme.shapes.medium)
                        .padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                MarketSellerBlock(post.seller, onOpenSeller)
                RelatedMarketRow(
                    title = stringResource(R.string.market_archive_other),
                    posts = relatedPosts,
                    likedIds = likedIds,
                    nowMillis = nowMillis,
                    onOpen = onOpenPost,
                    onLike = onLike,
                    onSeeAll = onOpenSeller,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "SOLD OUT")
@Composable
private fun SoldOutPreview() = SoldOutPreviewContent()

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "SOLD OUT・いいね済み")
@Composable
private fun SoldOutLikedPreview() = SoldOutPreviewContent(liked = true)

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "SOLD OUT・ほかの記憶なし")
@Composable
private fun SoldOutWithoutRelatedPreview() = SoldOutPreviewContent(showRelated = false)

@Composable
private fun SoldOutPreviewContent(liked: Boolean = false, showRelated: Boolean = true) {
    MemoryMartTheme {
        val posts = SamplePosts.create(SampleMemoryRepository, 0)
        val post = posts.first { it.isSoldOut }.let { if (liked) it.copy(likeCount = it.likeCount + 1) else it }
        SoldOutScreen(
            post = post,
            relatedPosts = if (showRelated) relatedMarketPosts(post, posts).bySeller else emptyList(),
            likedIds = if (liked) setOf(post.id) else emptySet(),
            nowMillis = 0,
            onBack = {},
            onOpenSeller = {},
            onOpenPost = {},
            onLike = {},
        )
    }
}
