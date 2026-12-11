package jp.ac.memorymart.ui.market.search

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.domain.SearchFilter
import jp.ac.memorymart.domain.SearchSort
import jp.ac.memorymart.domain.SellerKind
import jp.ac.memorymart.ui.market.MarketGlyph
import jp.ac.memorymart.ui.market.MarketIcon
import jp.ac.memorymart.ui.market.MarketStyle
import jp.ac.memorymart.ui.shelf.chipRes
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun SearchToolbar(
    resultCount: Int,
    sort: SearchSort,
    conditionCount: Int,
    onSort: () -> Unit,
    onFilter: () -> Unit,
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
        TextButton(onClick = onFilter, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
            Text(stringResource(R.string.search_filter))
            if (conditionCount > 0) {
                Text(
                    stringResource(R.string.search_condition_count, conditionCount),
                    modifier = Modifier.padding(start = 4.dp)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f), CircleShape)
                        .padding(horizontal = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
internal fun SearchConditions(filter: SearchFilter, onChange: (SearchFilter) -> Unit) {
    if (filter.conditionCount == 0) return
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
            .padding(horizontal = MarketStyle.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
    ) {
        MemoryCategory.entries.filter { it in filter.categories }.forEach { category ->
            ConditionChip(stringResource(category.chipRes())) {
                onChange(filter.copy(categories = filter.categories - category))
            }
        }
        if (filter.excludeSoldOut) {
            ConditionChip(stringResource(R.string.search_exclude_sold_out)) {
                onChange(filter.copy(excludeSoldOut = false))
            }
        }
        if (filter.sellerKind != SellerKind.ALL) {
            ConditionChip(stringResource(filter.sellerKind.labelRes())) {
                onChange(filter.copy(sellerKind = SellerKind.ALL))
            }
        }
    }
}

@Composable
private fun ConditionChip(label: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            .padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        SearchIconButton(MarketIcon.CLOSE, stringResource(R.string.search_remove_condition, label), onRemove)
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
        SearchSort.entries.forEach { option ->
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

@Composable
internal fun SearchFilterSheet(
    state: SearchUiState,
    onApply: (SearchFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(state.filter) }
    SearchSheet(onDismiss) {
        FilterOptions(
            draft = draft,
            count = state.countFor(draft),
            onChange = { draft = it },
            onApply = { onApply(draft) },
            onDismiss = onDismiss,
        )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterOptions(
    draft: SearchFilter,
    count: Int,
    onChange: (SearchFilter) -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = MarketStyle.horizontalPadding)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(
                onClick = { onChange(SearchFilter()) },
                modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
            ) {
                Text(stringResource(R.string.search_reset))
            }
            SearchIconButton(MarketIcon.CLOSE, stringResource(R.string.market_close), onDismiss)
        }
        Column(
            modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(stringResource(R.string.search_category), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap)) {
                    MemoryCategory.entries.forEach { category ->
                        val selected = category in draft.categories
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val categories = if (selected) draft.categories - category else draft.categories + category
                                onChange(draft.copy(categories = categories))
                            },
                            label = { Text(stringResource(category.chipRes())) },
                            modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = colors.onSurfaceVariant,
                                selectedContainerColor = colors.secondary.copy(alpha = 0.2f),
                                selectedLabelColor = colors.onSurface,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = selected, borderColor = colors.outline,
                                selectedBorderColor = colors.secondary, selectedBorderWidth = 1.dp,
                            ),
                        )
                    }
                }
            }
            Column(Modifier.selectableGroup()) {
                Text(stringResource(R.string.search_status), style = MaterialTheme.typography.titleMedium)
                RadioOption(stringResource(R.string.market_category_all), !draft.excludeSoldOut) {
                    onChange(draft.copy(excludeSoldOut = false))
                }
                RadioOption(stringResource(R.string.search_exclude_sold_out), draft.excludeSoldOut) {
                    onChange(draft.copy(excludeSoldOut = true))
                }
            }
            Column(Modifier.selectableGroup()) {
                Text(stringResource(R.string.search_seller), style = MaterialTheme.typography.titleMedium)
                SellerKind.entries.forEach { option ->
                    RadioOption(stringResource(option.labelRes()), option == draft.sellerKind) {
                        onChange(draft.copy(sellerKind = option))
                    }
                }
            }
        }
        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                .heightIn(min = MarketStyle.minTouchTarget),
        ) {
            Text(stringResource(R.string.search_view_count, count))
        }
    }
}

@Composable
private fun RadioOption(label: String, checked: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
            .selectable(selected = checked, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RadioButton(
            selected = checked, onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.onSurface),
        )
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun SearchSort.labelRes(): Int = when (this) {
    SearchSort.NEWEST -> R.string.search_newest
    SearchSort.MOST_LIKED -> R.string.search_most_liked
    SearchSort.OLDEST_MEMORY -> R.string.search_oldest
}

private fun SellerKind.labelRes(): Int = when (this) {
    SellerKind.ALL -> R.string.market_category_all
    SellerKind.OFFICIAL -> R.string.search_official
    SellerKind.USERS -> R.string.search_users
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SearchToolbarPreview() = MemoryMartTheme { SearchToolbar(12, SearchSort.NEWEST, 2, {}, {}) }

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SortSheetPreview() = MemoryMartTheme { SortOptions(SearchSort.NEWEST) {} }

@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun FilterSheetPreview() = MemoryMartTheme { FilterOptions(SearchFilter(), 12, {}, {}, {}) }
