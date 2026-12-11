package jp.ac.memorymart.ui.market.search

import androidx.compose.foundation.ScrollState

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.PackageMotif
import jp.ac.memorymart.ui.components.illustration.IllustrationState
import jp.ac.memorymart.ui.components.illustration.PackageIllustration
import jp.ac.memorymart.ui.market.MarketGlyph
import jp.ac.memorymart.ui.market.MarketIcon
import jp.ac.memorymart.ui.market.MarketStyle
import jp.ac.memorymart.ui.shelf.chipRes
import jp.ac.memorymart.ui.shelf.popRes
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun SearchField(
    query: String,
    mode: SearchMode,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onClear: () -> Unit,
    inputModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val placeholder = stringResource(R.string.market_search_placeholder)
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = MarketStyle.horizontalPadding, vertical = 8.dp)
            .background(colors.surfaceVariant, CircleShape)
            .heightIn(min = MarketStyle.minTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (mode == SearchMode.LANDING) {
            val description = stringResource(R.string.search_icon)
            Box(
                modifier = Modifier.size(MarketStyle.minTouchTarget)
                    .semantics { contentDescription = description },
                contentAlignment = Alignment.Center,
            ) {
                MarketGlyph(MarketIcon.SEARCH, colors.onSurfaceVariant, size = 20.dp)
            }
        } else {
            SearchIconButton(MarketIcon.BACK, stringResource(R.string.auth_back), onBack)
        }
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f).then(inputModifier)
                .heightIn(min = MarketStyle.minTouchTarget)
                .padding(end = if (query.isEmpty()) 16.dp else 0.dp)
                .semantics { contentDescription = placeholder },
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
            cursorBrush = SolidColor(colors.onSurface),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            decorationBox = { innerField ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(placeholder, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    innerField()
                }
            },
        )
        if (query.isNotEmpty()) {
            SearchIconButton(MarketIcon.CLOSE, stringResource(R.string.search_clear_input), onClear)
        }
    }
}

@Composable
internal fun SearchIconButton(icon: MarketIcon, description: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(MarketStyle.minTouchTarget).semantics { contentDescription = description },
    ) {
        MarketGlyph(icon, MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchLanding(
    state: SearchUiState,
    onSubmit: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClearHistory: () -> Unit,
    onCategory: (MemoryCategory) -> Unit,
    scrollState: ScrollState,
) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(scrollState)
            .padding(
                start = MarketStyle.horizontalPadding, end = MarketStyle.horizontalPadding,
                top = 8.dp, bottom = MarketStyle.tabContentBottomPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        if (state.history.isNotEmpty()) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.search_history),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(onClick = onClearHistory, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
                        Text(stringResource(R.string.search_clear_history))
                    }
                }
                state.history.forEach { query ->
                    HistoryRow(query, onSelect = { onSubmit(query) }, onDelete = { onRemove(query) })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(MarketStyle.cardGap)) {
            Text(stringResource(R.string.search_categories), style = MaterialTheme.typography.titleMedium)
            MemoryCategory.entries.chunked(2).forEach { categories ->
                Row(horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap)) {
                    categories.forEach { category ->
                        CategoryTile(category, { onCategory(category) }, Modifier.weight(1f))
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(MarketStyle.cardGap)) {
            Text(stringResource(R.string.search_keywords), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap)) {
                state.keywords.forEach { keyword -> KeywordChip(keyword) { onSubmit(keyword) } }
            }
        }
    }
}

@Composable
private fun HistoryRow(query: String, onSelect: () -> Unit, onDelete: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SearchTextRow(query, MarketIcon.CLOCK, onSelect, Modifier.weight(1f))
        SearchIconButton(MarketIcon.CLOSE, stringResource(R.string.search_delete_history, query), onDelete)
    }
}

@Composable
private fun CategoryTile(category: MemoryCategory, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    val motif = when (category) {
        MemoryCategory.DRINK -> PackageMotif.ORANGE
        MemoryCategory.SNACK -> PackageMotif.TOAST
        MemoryCategory.CAN -> PackageMotif.POT
        MemoryCategory.DELIVERY -> PackageMotif.ENVELOPE
    }
    Column(
        modifier = modifier.clip(shape).background(colors.surfaceVariant)
            .heightIn(min = MarketStyle.minTouchTarget)
            .clickable(role = Role.Button, onClick = onClick).padding(10.dp),
    ) {
        PackageIllustration(
            category, motif, IllustrationState.STOCKED,
            modifier = Modifier.size(width = 72.dp, height = 48.dp),
        )
        Text(stringResource(category.chipRes()), style = MaterialTheme.typography.labelLarge)
        Text(
            stringResource(category.popRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun KeywordChip(keyword: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)
            .clip(CircleShape).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            keyword,
            modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
internal fun SearchSuggestions(
    query: String,
    suggestions: List<String>,
    onSubmit: (String) -> Unit,
    scrollState: ScrollState,
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(scrollState)
            .padding(horizontal = MarketStyle.horizontalPadding)
            .padding(bottom = MarketStyle.tabContentBottomPadding),
    ) {
        if (suggestions.isEmpty()) {
            SearchTextRow(stringResource(R.string.search_submit_query, query), MarketIcon.SEARCH, { onSubmit(query) })
        } else {
            suggestions.forEach { suggestion ->
                SearchTextRow(suggestion, MarketIcon.SEARCH, { onSubmit(suggestion) })
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    }
}

@Composable
private fun SearchTextRow(label: String, icon: MarketIcon, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MarketGlyph(icon, MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SearchFieldPreview() = MemoryMartTheme { SearchField("", SearchMode.LANDING, {}, {}, {}, {}) }

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun HistoryRowPreview() = MemoryMartTheme {
    HistoryRow(stringResource(R.string.chip_drink), {}, {})
}

@Preview(showBackground = true, widthDp = 170)
@Composable
private fun CategoryTilePreview() = MemoryMartTheme { CategoryTile(MemoryCategory.DRINK, {}) }

@Preview(showBackground = true)
@Composable
private fun KeywordChipPreview() = MemoryMartTheme { KeywordChip(stringResource(R.string.chip_drink)) {} }

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SuggestionRowPreview() = MemoryMartTheme {
    SearchTextRow(stringResource(R.string.chip_delivery), MarketIcon.SEARCH, {})
}

@Preview(showBackground = true, widthDp = 360, heightDp = 480)
@Composable
private fun SearchLandingPreview() = MemoryMartTheme {
    SearchLanding(SearchUiState(), {}, {}, {}, {}, rememberScrollState())
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun SearchSuggestionsPreview() = MemoryMartTheme {
    val query = stringResource(R.string.chip_drink)
    SearchSuggestions(query, listOf(query), {}, rememberScrollState())
}
