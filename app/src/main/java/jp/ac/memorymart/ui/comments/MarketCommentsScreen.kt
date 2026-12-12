package jp.ac.memorymart.ui.comments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.Comment
import jp.ac.memorymart.data.repository.SampleMemoryRepository
import jp.ac.memorymart.data.sample.SampleComments
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.format.CommentText
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.ui.theme.MartDimens
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.detail.rememberMarketTime
import jp.ac.memorymart.ui.home.ageLabel
import jp.ac.memorymart.ui.home.SellerAvatar
import jp.ac.memorymart.ui.main.MarketStyle
import kotlinx.coroutines.flow.first

@Composable
internal fun MarketCommentExcerpt(
    comments: List<Comment>,
    nowMillis: Long,
    onSeeAll: () -> Unit,
    onWrite: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.market_comment_heading, comments.size),
            style = MaterialTheme.typography.titleMedium,
        )
        if (comments.isEmpty()) {
            Text(
                stringResource(R.string.market_comment_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        comments.takeLast(3).forEach { comment -> MarketCommentRow(comment, nowMillis) }
        if (comments.size > 3) {
            TextButton(onClick = onSeeAll, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
                Text(stringResource(R.string.market_all_comments, comments.size))
            }
        }
        Text(
            stringResource(R.string.market_write_comment),
            modifier = Modifier.fillMaxWidth().clip(CircleShape)
                .background(colors.surfaceVariant)
                .clickable(role = Role.Button, onClick = onWrite)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .heightIn(min = 24.dp),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun MarketCommentRow(comment: Comment, nowMillis: Long, onDelete: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SellerAvatar(comment.author)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val me = stringResource(R.string.market_comment_me)
            val authorName = comment.author.displayName
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onDelete == null || authorName != me) {
                    Text(authorName, style = MaterialTheme.typography.labelLarge)
                }
                if (onDelete != null) {
                    Text(
                        me,
                        modifier = Modifier.background(colors.secondary.copy(alpha = 0.12f), CircleShape)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Text(
                    ageLabel(TimeAgoFormatter.format(comment.postedAtMillis, nowMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Text(comment.text, style = MaterialTheme.typography.bodyMedium)
        }
        if (onDelete != null) {
            val description = stringResource(R.string.market_comment_delete_description)
            TextButton(
                onClick = onDelete,
                modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)
                    .semantics { contentDescription = description },
            ) {
                Text(stringResource(R.string.market_comment_delete), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
internal fun MarketCommentsScreen(
    comments: List<Comment>,
    currentSellerId: String,
    requestInputFocus: Boolean,
    onFocusConsumed: () -> Unit,
    onSend: (String) -> Comment?,
    onDelete: (String) -> Unit,
    onBack: () -> Unit,
    draft: String,
    onDraftChange: (String) -> Unit,
) {
    val nowMillis = rememberMarketTime()
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var scrollToId by remember { mutableStateOf<String?>(null) }
    var pendingDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(requestInputFocus, lifecycle) {
        if (requestInputFocus) {
            lifecycle.currentStateFlow.first { it == Lifecycle.State.RESUMED }
            withFrameNanos { }
            if (focusRequester.requestFocus()) {
                withFrameNanos { }
                keyboard?.show()
                onFocusConsumed()
            }
        }
    }
    LaunchedEffect(comments, scrollToId) {
        val id = scrollToId ?: return@LaunchedEffect
        val index = comments.indexOfFirst { it.id == id }
        if (index >= 0) {
            listState.scrollToItem(index)
            scrollToId = null
        }
    }

    pendingDelete?.let { commentId ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            text = { Text(stringResource(R.string.market_comment_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDelete(commentId)
                }) { Text(stringResource(R.string.market_comment_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.market_comment_cancel))
                }
            },
        )
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = { MarketPageBar(stringResource(R.string.market_comments), onBack) },
        bottomBar = {
            MarketCommentInput(
                text = draft,
                onTextChange = { if (CommentText.length(it) <= CommentText.MAX_LENGTH) onDraftChange(it) },
                onSend = {
                    onSend(draft)?.let { comment ->
                        onDraftChange("")
                        scrollToId = comment.id
                    }
                },
                inputModifier = Modifier.focusRequester(focusRequester),
            )
        },
    ) { padding ->
        val content = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
        if (comments.isEmpty()) {
            Box(content.padding(horizontal = MartDimens.screenHorizontal), contentAlignment = Alignment.Center) {
                Text(
                    stringResource(R.string.market_comments_empty_screen),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier = content,
                state = listState,
                contentPadding = PaddingValues(horizontal = MartDimens.screenHorizontal, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(comments, key = { it.id }) { comment ->
                    MarketCommentRow(
                        comment, nowMillis,
                        onDelete = if (comment.author.id == currentSellerId) {
                            { pendingDelete = comment.id }
                        } else null,
                    )
                }
            }
        }
    }
}

@Composable
private fun MarketCommentInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    inputModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val length = CommentText.length(text)
    val showCounter = CommentText.MAX_LENGTH - length < CommentText.COUNTER_REMAINING
    Column(Modifier.background(colors.background).navigationBarsPadding()) {
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = MartDimens.screenHorizontal, vertical = 8.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f).then(inputModifier),
                placeholder = { Text(stringResource(R.string.market_write_comment)) },
                maxLines = 4,
                shape = RoundedCornerShape(MartDimens.corner),
                supportingText = if (showCounter) {
                    {
                        Text(
                            stringResource(R.string.market_comment_counter, length, CommentText.MAX_LENGTH),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End,
                        )
                    }
                } else null,
            )
            Button(
                onClick = onSend,
                enabled = CommentText.forSubmission(text) != null,
                modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
            ) {
                Text(stringResource(R.string.market_comment_send))
            }
        }
    }
}

private fun previewComments(): List<Comment> {
    val posts = SamplePosts.create(SampleMemoryRepository, 0)
    return SampleComments.create(posts, 0).values.first { it.size == 4 }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketCommentRowPreview() {
    MemoryMartTheme {
        MarketCommentRow(previewComments().first().copy(author = SamplePosts.currentSeller), 0, onDelete = {})
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketCommentExcerptPreview() {
    MemoryMartTheme { MarketCommentExcerpt(previewComments(), 0, {}, {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 620)
@Composable
private fun MarketCommentsScreenPreview() {
    MemoryMartTheme {
        var draft by remember { mutableStateOf("") }
        MarketCommentsScreen(previewComments(), SamplePosts.currentSeller.id, false, {}, { null }, {}, {}, draft, { draft = it })
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketCommentInputPreview() {
    MemoryMartTheme { MarketCommentInput(previewComments().joinToString("") { it.text }.take(86), {}, {}) }
}
