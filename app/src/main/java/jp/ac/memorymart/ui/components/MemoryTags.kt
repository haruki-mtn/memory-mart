package jp.ac.memorymart.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.repository.PostReadException
import jp.ac.memorymart.data.repository.TagSource
import jp.ac.memorymart.domain.model.TagFilter
import jp.ac.memorymart.domain.model.TagOption
import jp.ac.memorymart.domain.model.TagOptions
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.preview.PreviewData
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class TagState(val options: TagOptions? = null, val failed: Boolean = false)

internal class TagLoader(
    private val source: TagSource?,
    private val scope: CoroutineScope,
    private val onLoaded: (TagOptions) -> Unit = {},
) {
    private val state = MutableStateFlow(TagState())
    val tags = state.asStateFlow()
    private var job: Job? = null

    init { load() }

    fun load() {
        val repository = source ?: return
        job?.cancel()
        state.value = TagState()
        job = scope.launch {
            state.value = try {
                TagState(repository.tags().also(onLoaded))
            } catch (_: PostReadException) {
                TagState(failed = true)
            }
        }
    }
}

@Composable
internal fun MemoryTags(
    state: TagState,
    selected: TagFilter,
    retry: () -> Unit,
    onContent: (TagOption) -> Unit,
    onEmotion: (TagOption) -> Unit,
    enabled: Boolean = true,
) {
    val options = state.options
    when {
        state.failed -> TextButton(
            onClick = retry,
            enabled = enabled,
            modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
        ) { Text(stringResource(R.string.tag_retry)) }
        options == null -> Text(
            stringResource(R.string.tag_loading),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        else -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TagRow(stringResource(R.string.tag_content), options.contents, selected.contents, enabled, onContent)
            TagRow(stringResource(R.string.tag_emotion), options.emotions, selected.emotions, enabled, onEmotion)
        }
    }
}

@Composable
private fun TagRow(
    label: String, options: List<TagOption>, selected: Set<String>, enabled: Boolean, toggle: (TagOption) -> Unit,
) {
    if (options.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val chipColors = FilterChipDefaults.filterChipColors(
        containerColor = colors.surface,
        labelColor = colors.onSurfaceVariant,
        selectedContainerColor = colors.secondary.copy(alpha = MARKET_SELECTION_TINT),
        selectedLabelColor = colors.onSecondary,
        disabledSelectedContainerColor = colors.surfaceVariant,
    )
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { tag ->
                val isSelected = tag.id in selected
                FilterChip(
                    selected = isSelected,
                    onClick = { toggle(tag) },
                    enabled = enabled,
                    label = { Text(tag.name, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium) },
                    modifier = Modifier.sizeIn(
                        minWidth = MarketStyle.minTouchTarget,
                        minHeight = MarketStyle.minTouchTarget,
                    ),
                    shape = CircleShape,
                    colors = chipColors,
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = enabled,
                        selected = isSelected,
                        borderColor = colors.outline,
                        selectedBorderColor = colors.secondary,
                        disabledBorderColor = colors.outlineVariant,
                        disabledSelectedBorderColor = colors.outlineVariant,
                        selectedBorderWidth = 1.dp,
                    ),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MemoryTagsPreview() = MemoryMartTheme {
    val options = PreviewData.tagOptions
    Column {
        MemoryTags(
            TagState(options), TagFilter(contents = setOf(options.contents.first().id)),
            retry = {}, onContent = {}, onEmotion = {},
        )
    }
}
