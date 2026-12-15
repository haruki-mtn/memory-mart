package jp.ac.memorymart.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.search.SearchSort
import jp.ac.memorymart.ui.main.MarketGlyph
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun SearchToolbar(
    resultCount: Int,
    sort: SearchSort,
    onSort: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = MarketStyle.horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.search_result_count, resultCount),
            Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        TextButton(onClick = onSort, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
            Text(stringResource(R.string.search_sort_button, stringResource(sort.labelRes())))
        }
    }
}

@Composable
internal fun SearchSortSheet(sort: SearchSort, onSelect: (SearchSort) -> Unit, onDismiss: () -> Unit) {
    SearchSheet(onDismiss) { SortOptions(sort, onSelect) }
}

@Composable
private fun SortOptions(sort: SearchSort, onSelect: (SearchSort) -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).selectableGroup()
            .padding(horizontal = MarketStyle.horizontalPadding, vertical = 8.dp),
    ) {
        Text(stringResource(R.string.search_sort), style = MaterialTheme.typography.titleMedium)
        listOf(SearchSort.NEWEST, SearchSort.OLDEST_MEMORY).forEach { option ->
            val selected = option == sort
            Row(
                Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(option) })
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(option.labelRes()), Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (selected) MarketGlyph(MarketIcon.CHECK, MaterialTheme.colorScheme.onSurface, size = 20.dp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchSheet(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
    ) {
        content()
    }
}

private fun SearchSort.labelRes(): Int = when (this) {
    SearchSort.NEWEST -> R.string.search_newest
    SearchSort.MOST_LIKED -> R.string.search_most_liked
    SearchSort.OLDEST_MEMORY -> R.string.search_oldest
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SearchToolbarPreview() = MemoryMartTheme { SearchToolbar(12, SearchSort.NEWEST, {}) }

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SortSheetPreview() = MemoryMartTheme { SortOptions(SearchSort.NEWEST) {} }
