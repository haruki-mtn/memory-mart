package jp.ac.memorymart.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.RemotePostInfo
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.ui.components.MarketPostPhotoGallery
import jp.ac.memorymart.ui.shelf.titleRes
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.home.ageLabel
import jp.ac.memorymart.ui.home.MarketPostIllustration
import jp.ac.memorymart.ui.main.MarketStyle

@Composable
internal fun RemotePostDetail(
    post: MarketPost,
    liked: Boolean,
    onLike: () -> Unit,
    onAsk: () -> Unit,
    onBack: () -> Unit,
    backLabel: String,
    deleting: Boolean = false,
    deleteFailed: Boolean = false,
    onDelete: () -> Unit = {},
    related: @Composable () -> Unit = {},
) {
    val remote = requireNotNull(post.remote)
    val now = rememberMarketTime()
    var confirming by rememberSaveable(post.id) { mutableStateOf(false) }
    BackHandler(enabled = deleting) {}
    Scaffold(
        topBar = { MarketPageBar(post.memory.title, onBack, backDescription = backLabel, backEnabled = !deleting) },
        bottomBar = { if (!deleting) MarketDetailBar(post, liked, onLike, onComments = {}, onAsk = onAsk) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()).padding(MarketStyle.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RemoteDetailArtwork(post)
            if (post.memory.title.isNotBlank()) {
                Text(post.memory.title, style = MaterialTheme.typography.headlineSmall)
            }
            Text(stringResource(R.string.price_zero), style = MaterialTheme.typography.titleLarge)
            Text(post.seller.displayName, style = MaterialTheme.typography.bodyMedium)
            if (post.postedAtMillis != Long.MIN_VALUE) {
                Text(ageLabel(TimeAgoFormatter.format(post.postedAtMillis, now)), style = MaterialTheme.typography.labelMedium)
            }
            if (post.memory.summary.isNotBlank()) Text(post.memory.summary, style = MaterialTheme.typography.bodyLarge)
            if (remote.emotionContext.isNotBlank()) {
                RemoteDetailField(stringResource(R.string.api_label_emotion), remote.emotionContext)
            }
            remote.recordedYear?.let {
                RemoteDetailField(stringResource(R.string.api_label_year), stringResource(R.string.api_recorded_year, it))
            }
            val shelf = remote.shelf?.let { stringResource(it.titleRes()) } ?: remote.categoryName
            if (!shelf.isNullOrBlank()) RemoteDetailField(stringResource(R.string.search_category), shelf)
            if (remote.hasAudio) RemoteAudioButton(post)
            if (remote.isMine) {
                TextButton(
                    enabled = !deleting,
                    onClick = { confirming = true },
                    modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                ) {
                    Text(stringResource(if (deleting) R.string.post_deleting else R.string.post_delete_link))
                }
                if (deleteFailed) {
                    Text(stringResource(R.string.post_delete_failed), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (!deleting) related()
        }
    }
    if (remote.isMine && confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.post_delete_title)) },
            text = { Text(stringResource(R.string.post_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (!deleting) {
                            confirming = false
                            onDelete()
                        }
                    },
                    modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                ) { Text(stringResource(R.string.post_delete)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirming = false },
                    modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                ) { Text(stringResource(R.string.post_cancel)) }
            },
        )
    }
}

@Composable
private fun RemoteDetailArtwork(post: MarketPost) {
    var visible by remember(post.id, post.remote?.sessionRevision) { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().onVisibilityChanged(minFractionVisible = 0f) { visible = it }) {
        val illustration: @Composable () -> Unit = {
            Box(
                Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) { MarketPostIllustration(post) }
        }
        if (visible && post.remote?.hasPhoto == true) MarketPostPhotoGallery(post, illustration)
        else illustration()
    }
}

@Composable
private fun RemoteDetailField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
private fun RemotePostDetailPreview() {
    val sample = SamplePosts.create(SampleMemoryRepository, 0).first()
    val post = sample.copy(
        likeCount = 0,
        remote = RemotePostInfo(
            sample.memory.category, null, 2026, sample.memory.containsNote, false, false, 0L, isMine = true,
        ),
    )
    MemoryMartTheme { RemotePostDetail(post, false, {}, {}, {}, stringResource(R.string.auth_back)) }
}
