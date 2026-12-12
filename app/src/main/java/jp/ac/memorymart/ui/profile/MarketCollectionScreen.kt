package jp.ac.memorymart.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.ui.components.MartButton
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.main.MarketStyle

@Composable
internal fun MarketCollectionScreen(
    title: String,
    emptyMessage: String,
    posts: List<MarketPost>,
    likedIds: Set<String>,
    onBack: () -> Unit,
    onOpen: (MarketPost) -> Unit,
    onLike: (String) -> Unit,
    onNewPost: (() -> Unit)? = null,
) {
    Scaffold(topBar = { MarketPageBar(title, onBack) }) { padding ->
        val content = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
        if (posts.isEmpty()) {
            Column(content) {
                MarketEmptyState(emptyMessage, Modifier.weight(1f).fillMaxWidth())
                if (onNewPost != null) {
                    MartButton(
                        stringResource(R.string.post_submit), onNewPost,
                        Modifier.padding(horizontal = MarketStyle.horizontalPadding, vertical = 12.dp),
                    )
                }
            }
        } else {
            MarketPostGrid(posts, likedIds, onOpen, onLike, content)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 520)
@Composable
private fun MarketCollectionPreview() {
    MemoryMartTheme {
        MarketCollectionScreen(
            stringResource(R.string.market_profile_posts), stringResource(R.string.market_profile_posts_empty),
            emptyList(), emptySet(), {}, {}, {}, {},
        )
    }
}
