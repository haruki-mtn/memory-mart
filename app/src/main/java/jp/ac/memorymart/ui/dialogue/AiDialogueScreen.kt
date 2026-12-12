package jp.ac.memorymart.ui.dialogue

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import jp.ac.memorymart.R
import jp.ac.memorymart.data.dialogue.DialogueProvider
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.ui.components.ArchiveBubble
import jp.ac.memorymart.ui.components.MartButton
import jp.ac.memorymart.ui.components.MartTextButton
import jp.ac.memorymart.ui.components.VisitorBubble
import jp.ac.memorymart.ui.components.rememberLightTick
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.theme.MartDimens
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
fun AiDialogueRoute(
    memory: Memory,
    provider: DialogueProvider,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    owner: ViewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current),
) {
    val viewModel: DialogueViewModel = viewModel(
        viewModelStoreOwner = owner,
        factory = DialogueViewModel.factory(memory, provider),
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AiDialogueScreen(
        state = state,
        onAsk = viewModel::ask,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun AiDialogueScreen(
    state: DialogueUiState,
    onAsk: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val tick = rememberLightTick()
    val waitingExtra = if (state.waiting) 1 else 0
    val promptExtra = if (state.lines.isEmpty() && !state.waiting) 1 else 0
    val totalItems = state.lines.size + waitingExtra + promptExtra
    LaunchedEffect(totalItems) {
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { MarketPageBar(state.memoryTitle, onBack) },
        bottomBar = {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.finished) {
                    MartButton(
                        text = stringResource(R.string.dialogue_back),
                        onClick = onBack,
                    )
                } else {
                    MartTextButton(
                        text = stringResource(R.string.dialogue_back),
                        onClick = onBack,
                    )
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.remainingQuestions.forEach { question ->
                                OutlinedButton(
                                    onClick = {
                                        tick()
                                        onAsk(question)
                                    },
                                    enabled = !state.waiting,
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(MartDimens.corner),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = question,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Start,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.lines.isEmpty() && !state.waiting) {
                item(key = "prompt") {
                    Text(
                        text = stringResource(R.string.dialogue_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(state.lines, key = { it.id }) { line ->
                when (line) {
                    is DialogueLine.Visitor -> VisitorBubble(text = line.text)
                    is DialogueLine.Archive -> ArchiveBubble(
                        text = line.text,
                        hasRecord = line.hasRecord,
                    )
                }
            }
            if (state.waiting) {
                item(key = "waiting") {
                    ArchiveBubble(
                        text = stringResource(R.string.dialogue_waiting),
                        hasRecord = true,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "対話")
@Composable
private fun AiDialoguePreview() {
    val memory = SampleMemories.all.first()
    MemoryMartTheme {
        AiDialogueScreen(
            state = DialogueUiState(
                memoryTitle = memory.title,
                lines = listOf(
                    DialogueLine.Visitor(id = 1, text = memory.dialogue[2].question),
                    DialogueLine.Archive(
                        id = 2,
                        text = memory.dialogue[2].answer,
                        hasRecord = false,
                    ),
                ),
                remainingQuestions = listOf(memory.dialogue[0].question),
            ),
            onAsk = {},
            onBack = {},
        )
    }
}
