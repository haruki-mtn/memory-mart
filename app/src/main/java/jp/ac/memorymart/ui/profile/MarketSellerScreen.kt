package jp.ac.memorymart.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.Seller
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.detail.MarketSellerName
import jp.ac.memorymart.ui.detail.rememberMarketTime
import jp.ac.memorymart.ui.home.MarketPostCard
import jp.ac.memorymart.ui.home.SellerAvatar
import jp.ac.memorymart.ui.main.MarketStyle

@Composable
internal fun MarketSellerScreen(
    seller: Seller,
    posts: List<MarketPost>,
    likedIds: Set<String>,
    onBack: () -> Unit,
    onOpen: (MarketPost) -> Unit,
    onLike: (String) -> Unit,
) {
    Scaffold(topBar = { MarketPageBar(seller.displayName, onBack) }) { padding ->
        MarketPostGrid(posts, likedIds, onOpen, onLike, Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            MarketSellerHeader(seller, posts.size, posts.sumOf { it.likeCount })
        }
    }
}

@Composable
internal fun MarketPostGrid(
    posts: List<MarketPost>,
    likedIds: Set<String>,
    onOpen: (MarketPost) -> Unit,
    onLike: (String) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
) {
    val nowMillis = rememberMarketTime()
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = MarketStyle.horizontalPadding, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
        verticalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
    ) {
        if (header != null) item(span = { GridItemSpan(maxLineSpan) }) { header() }
        items(posts, key = { it.id }) { post ->
            MarketPostCard(
                post, post.id in likedIds, TimeAgoFormatter.format(post.postedAtMillis, nowMillis),
                onOpen = { onOpen(post) },
                onToggleLike = { onLike(post.id) },
            )
        }
    }
}

@Composable
internal fun MarketEmptyState(message: String, modifier: Modifier = Modifier) {
    Box(modifier.padding(horizontal = MarketStyle.horizontalPadding), contentAlignment = Alignment.Center) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 180)
@Composable
private fun MarketEmptyPreview() {
    MemoryMartTheme { MarketEmptyState(stringResource(R.string.market_notice_empty), Modifier.fillMaxSize()) }
}

@Composable
private fun MarketSellerHeader(seller: Seller, postCount: Int, likeTotal: Int) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.Start) {
            SellerAvatar(seller, size = 64.dp)
            MarketSellerName(seller)
            if (seller.bio.isNotBlank()) Text(seller.bio, style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.market_seller_stats, postCount, likeTotal),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(stringResource(R.string.market_seller_posts), style = MaterialTheme.typography.titleMedium)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketSellerHeaderPreview() {
    MemoryMartTheme {
        val seller = SamplePosts.create(SampleMemoryRepository, 0).first { it.seller.isOfficial }.seller
        MarketSellerHeader(seller, 22, 1580)
    }
}
