package jp.ac.memorymart.ui.post

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import jp.ac.memorymart.domain.post.PostDraftValidator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.post.PostField
import jp.ac.memorymart.ui.theme.MemoryMartTheme

internal object PostFormStyle {
    val edge = 16.dp
    val gap = 14.dp
    val itemGap = 8.dp
    val touch = 48.dp
    val fieldGap = 4.dp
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
    field: PostField,
    value: String,
    onEdit: (PostField, String) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    enabled: Boolean = true,
) {
    val label = stringResource(field.labelRes())
    val colors = MaterialTheme.colorScheme
    var focused by remember { mutableStateOf(false) }
    var visited by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PostFormStyle.fieldGap)) {
        DraftHeading(label, required)
        TextField(
            value = value,
            onValueChange = { onEdit(field, it) },
            modifier = Modifier.fillMaxWidth().onFocusChanged {
                if (focused && !it.isFocused) visited = true
                focused = it.isFocused
            }.semantics { contentDescription = label },
            enabled = enabled,
            singleLine = !field.multiline,
            minLines = if (field.multiline) 3 else 1,
            maxLines = if (field.multiline) Int.MAX_VALUE else 1,
            shape = MaterialTheme.shapes.medium,
            colors = draftFieldColors(),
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
internal fun PriceRow(value: String, onEdit: (String) -> Unit, enabled: Boolean) {
    DraftNumberField(
        label = stringResource(R.string.post_price_yen),
        value = value, onEdit = onEdit, enabled = enabled,
        placeholder = stringResource(R.string.price_zero),
        validationMessage = if (PostDraftValidator.parsePrice(value) == null) {
            stringResource(R.string.post_price_invalid)
        } else null,
    )
}

@Composable
internal fun DraftNumberField(
    label: String,
    value: String,
    onEdit: (String) -> Unit,
    enabled: Boolean,
    placeholder: String? = null,
    validationMessage: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.fieldGap)) {
        DraftHeading(label)
        TextField(
            value = value,
            onValueChange = onEdit,
            placeholder = placeholder?.let { hint -> { Text(hint) } },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = MaterialTheme.shapes.medium,
            colors = draftFieldColors(),
            supportingText = validationMessage?.let { message ->
                { Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            },
        )
    }
}

@Composable
private fun draftFieldColors(): TextFieldColors {
    val colors = MaterialTheme.colorScheme
    return TextFieldDefaults.colors(
        focusedContainerColor = colors.surfaceVariant,
        unfocusedContainerColor = colors.surfaceVariant,
        disabledContainerColor = colors.surfaceVariant,
        focusedIndicatorColor = colors.secondary,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        cursorColor = colors.secondary,
        focusedPlaceholderColor = colors.onSurfaceVariant,
        unfocusedPlaceholderColor = colors.onSurfaceVariant,
    )
}

private fun PostField.labelRes(): Int = when (this) {
    PostField.TITLE -> R.string.post_title
    PostField.SUMMARY -> R.string.post_summary
}

private fun PostField.requiredMessage(): Int = when (this) {
    PostField.TITLE -> R.string.post_missing_title
    else -> R.string.post_required
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DraftFieldPreview() {
    MemoryMartTheme { DraftTextField(PostField.TITLE, "", { _, _ -> }, required = true) }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PriceRowPreview() {
    MemoryMartTheme { PriceRow("500", {}, true) }
}
