package jp.ac.memorymart.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.Memory
import jp.ac.memorymart.data.sample.SampleMemories
import jp.ac.memorymart.domain.format.MemoryLabelFormatter
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
fun IngredientLabel(
    memory: Memory,
    modifier: Modifier = Modifier,
) {
    val ingredients = MemoryLabelFormatter.ingredientsText(
        memory = memory,
        containsFormat = stringResource(R.string.label_contains),
    )
    val volume = MemoryLabelFormatter.contentVolumeText(memory)
    val expiry = MemoryLabelFormatter.expiryText(
        category = memory.category,
        drink = stringResource(R.string.expiry_drink),
        snack = stringResource(R.string.expiry_snack),
        can = stringResource(R.string.expiry_can),
        delivery = stringResource(R.string.expiry_delivery),
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(4.dp),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (memory.ingredients.isEmpty()) {
            EmptyIngredients(note = ingredients)
        } else {
            LabelLine(name = stringResource(R.string.label_ingredients), value = ingredients)
        }
        LabelLine(name = stringResource(R.string.label_content_volume), value = volume)
        LabelLine(name = stringResource(R.string.label_expiry), value = expiry)
    }
}

@Composable
private fun EmptyIngredients(note: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.label_ingredients) + "：",
            fontWeight = FontWeight.Light,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.label_no_record),
            modifier = Modifier
                .dashedRoundBorder(
                    color = MaterialTheme.colorScheme.outline,
                    cornerRadius = 4.dp,
                )
                .padding(horizontal = 6.dp, vertical = 1.dp),
            fontWeight = FontWeight.Light,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
        )
        if (note.isNotBlank()) {
            Text(
                text = note,
                fontWeight = FontWeight.Light,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
            )
        }
    }
}

@Composable
private fun LabelLine(name: String, value: String) {
    val nameColor = MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = nameColor)) {
                append(name)
                append("：")
            }
            withStyle(SpanStyle(color = valueColor)) {
                append(value)
            }
        },
        fontWeight = FontWeight.Light,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    )
}

@Preview(showBackground = true, widthDp = 360, name = "成分表示・写真と音声")
@Composable
private fun IngredientLabelPreview() {
    MemoryMartTheme {
        IngredientLabel(
            memory = SampleMemories.all.first { it.id == SampleMemories.ID_SUMMER_SEA },
            modifier = Modifier.padding(24.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360, name = "成分表示・手紙")
@Composable
private fun IngredientLabelLetterPreview() {
    MemoryMartTheme {
        IngredientLabel(
            memory = SampleMemories.all.first { it.id == SampleMemories.ID_TO_FUTURE },
            modifier = Modifier.padding(24.dp),
        )
    }
}
