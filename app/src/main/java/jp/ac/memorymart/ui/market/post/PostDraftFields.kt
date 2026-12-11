package jp.ac.memorymart.ui.market.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.domain.DraftField
import jp.ac.memorymart.domain.FIRST_RECORD_YEAR
import jp.ac.memorymart.domain.MAX_POST_KEYWORDS
import jp.ac.memorymart.domain.PostDraft
import jp.ac.memorymart.ui.market.MarketGlyph
import jp.ac.memorymart.ui.market.MarketIcon
import jp.ac.memorymart.ui.theme.MemoryMartTheme

internal object PostFormStyle {
    val edge = 16.dp
    val gap = 14.dp
    val itemGap = 8.dp
    val touch = 48.dp
    val photoSize = 96.dp
}

@Composable
internal fun DraftHeading(label: String, required: Boolean = false) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        if (required) {
            Text(
                stringResource(R.string.post_required),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
internal fun DraftTextField(
    field: DraftField,
    value: String,
    onEdit: (DraftField, String) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    onDone: (() -> Unit)? = null,
) {
    val label = stringResource(field.labelRes())
    val colors = MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    var visited by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        DraftHeading(label, required)
        TextField(
            value = value,
            onValueChange = { onEdit(field, it) },
            modifier = Modifier.fillMaxWidth().onFocusChanged {
                if (focused && !it.isFocused) visited = true
                focused = it.isFocused
            }.semantics { contentDescription = label },
            placeholder = if (field == DraftField.DESTINATION) {
                { Text(stringResource(R.string.post_destination_example)) }
            } else null,
            singleLine = !field.multiline,
            minLines = if (field.multiline) 3 else 1,
            maxLines = if (field.multiline) Int.MAX_VALUE else 1,
            keyboardOptions = if (onDone == null) KeyboardOptions.Default else KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = if (onDone == null) KeyboardActions.Default else KeyboardActions(onDone = { onDone() }),
            shape = MaterialTheme.shapes.medium,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceVariant,
                unfocusedContainerColor = colors.surfaceVariant,
                focusedIndicatorColor = colors.secondary.copy(alpha = 0f),
                unfocusedIndicatorColor = colors.secondary.copy(alpha = 0f),
            ),
        )
        Row(Modifier.fillMaxWidth()) {
            val showMissing = required && visited && !focused && value.isBlank()
            Text(
                if (showMissing) stringResource(field.requiredMessage()) else "",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.post_counter, value.codePointCount(0, value.length), field.limit),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun DeliveryFields(
    draft: PostDraft,
    onEdit: (DraftField, String) -> Unit,
    onHandedOver: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
        DraftTextField(DraftField.DESTINATION, draft.value(DraftField.DESTINATION), onEdit, required = true)
        DraftTextField(DraftField.LETTER, draft.value(DraftField.LETTER), onEdit)
        val label = stringResource(R.string.post_handed_over)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = draft.handedOver,
                onCheckedChange = onHandedOver,
                modifier = Modifier.semantics { contentDescription = label },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PostDetails(
    draft: PostDraft,
    onEdit: (DraftField, String) -> Unit,
    onYear: (Int) -> Unit,
    onMonth: (Int) -> Unit,
    onAddKeyword: () -> Unit,
    onRemoveKeyword: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
        DraftHeading(stringResource(R.string.post_recorded_month))
        Row(horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
            DateDropdown(
                current = draft.recordedMonth.year,
                choices = draft.currentMonth.year downTo FIRST_RECORD_YEAR,
                format = R.string.post_year,
                onSelect = onYear,
                modifier = Modifier.weight(1f),
            )
            DateDropdown(
                current = draft.recordedMonth.monthValue,
                choices = 1..12,
                format = R.string.post_month,
                onSelect = onMonth,
                modifier = Modifier.weight(1f),
            )
        }
        listOf(DraftField.PLACE, DraftField.COMPANIONS, DraftField.FEELING).forEach { field ->
            DraftTextField(field, draft.value(field), onEdit)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            val keyword = draft.value(DraftField.KEYWORD)
            DraftTextField(DraftField.KEYWORD, keyword, onEdit, Modifier.weight(1f), onDone = onAddKeyword)
            TextButton(
                onClick = onAddKeyword,
                enabled = keyword.isNotBlank() && keyword.trim() !in draft.keywords &&
                    draft.keywords.size < MAX_POST_KEYWORDS,
                modifier = Modifier.heightIn(min = PostFormStyle.touch),
            ) { Text(stringResource(R.string.post_add_keyword)) }
        }
        Text(
            stringResource(R.string.post_counter, draft.keywords.size, MAX_POST_KEYWORDS),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
            draft.keywords.forEach { keyword ->
                KeywordChip(keyword) { onRemoveKeyword(keyword) }
            }
        }
    }
}

@Composable
private fun DateDropdown(current: Int, choices: Iterable<Int>, format: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = PostFormStyle.touch)
                .clip(MaterialTheme.shapes.medium).background(colors.surfaceVariant)
                .clickable(role = Role.Button) { expanded = true }.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(format, current))
            Text(stringResource(R.string.post_dropdown), color = colors.onSurfaceVariant)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 320.dp),
            containerColor = colors.surface,
            tonalElevation = 0.dp,
        ) {
            choices.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(stringResource(format, choice)) },
                    onClick = {
                        onSelect(choice)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun KeywordChip(keyword: String, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val remove = stringResource(R.string.post_remove_keyword, keyword)
    Row(
        Modifier.background(colors.surfaceVariant, CircleShape).padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(keyword, style = MaterialTheme.typography.bodySmall)
        IconButton(
            onClick = onRemove,
            modifier = Modifier.semantics { contentDescription = remove },
        ) { MarketGlyph(MarketIcon.CLOSE, colors.onSurfaceVariant, size = 15.dp) }
    }
}

@Composable
internal fun PriceRow() {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            DraftHeading(stringResource(R.string.post_price))
            Text(stringResource(R.string.price_zero), style = MaterialTheme.typography.titleMedium)
        }
        Text(
            stringResource(R.string.post_price_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun DraftField.labelRes(): Int = when (this) {
    DraftField.TITLE -> R.string.post_title
    DraftField.SUMMARY -> R.string.post_summary
    DraftField.BACKGROUND -> R.string.post_background
    DraftField.DESTINATION -> R.string.post_destination
    DraftField.LETTER -> R.string.post_letter
    DraftField.PLACE -> R.string.post_place
    DraftField.COMPANIONS -> R.string.post_companions
    DraftField.FEELING -> R.string.post_feeling
    DraftField.KEYWORD -> R.string.post_keyword
}

private fun DraftField.requiredMessage(): Int = when (this) {
    DraftField.TITLE -> R.string.post_missing_title
    DraftField.SUMMARY -> R.string.post_missing_summary
    DraftField.DESTINATION -> R.string.post_missing_destination
    else -> R.string.post_required
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DraftFieldPreview() {
    MemoryMartTheme { DraftTextField(DraftField.TITLE, "", { _, _ -> }, required = true) }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DeliveryFieldsPreview() {
    MemoryMartTheme { DeliveryFields(PostDraft().selectCategory(MemoryCategory.DELIVERY), { _, _ -> }, {}) }
}

@Preview(showBackground = true)
@Composable
private fun KeywordChipPreview() {
    MemoryMartTheme { KeywordChip(stringResource(R.string.post_keyword)) {} }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PriceRowPreview() {
    MemoryMartTheme { PriceRow() }
}
