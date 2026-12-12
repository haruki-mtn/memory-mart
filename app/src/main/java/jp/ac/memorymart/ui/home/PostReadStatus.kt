package jp.ac.memorymart.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.main.MarketStyle

@Composable
internal fun PostReadMessage(status: PostLoadStatus, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (status == PostLoadStatus.Loading) CircularProgressIndicator()
        Text(stringResource(status.messageRes()), textAlign = TextAlign.Center)
        if (status == PostLoadStatus.Failed || status == PostLoadStatus.Unauthorized) {
            TextButton(onClick = onRetry, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
                Text(stringResource(R.string.api_posts_retry))
            }
        }
    }
}

internal fun PostLoadStatus.messageRes(): Int = when (this) {
    PostLoadStatus.Loading -> R.string.api_posts_loading
    PostLoadStatus.Ready -> R.string.api_posts_empty
    PostLoadStatus.Failed -> R.string.api_posts_failed
    PostLoadStatus.Unauthorized -> R.string.api_posts_unauthorized
    PostLoadStatus.Unconfigured -> R.string.market_cloud_unavailable
}

@Preview(showBackground = true)
@Composable
private fun PostReadMessagePreview() {
    MemoryMartTheme { PostReadMessage(PostLoadStatus.Failed, {}) }
}
