package jp.ac.memorymart.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.ui.main.MarketGlyph
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.main.MarketStyle

internal const val MARKET_SELECTION_TINT = 0.12f

@Composable
internal fun MarketChoiceRow(label: String, selected: Boolean, enabled: Boolean = true, onSelect: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val highlighted = selected && enabled
    Row(
        Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
            .clip(shape)
            .background(if (highlighted) colors.secondary.copy(alpha = MARKET_SELECTION_TINT) else colors.surface)
            .border(1.dp, if (highlighted) colors.secondary else colors.outline, shape)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label, Modifier.weight(1f).padding(end = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
        )
        Box(Modifier.size(20.dp)) {
            if (selected) MarketGlyph(
                MarketIcon.CHECK, if (enabled) colors.secondary else colors.onSurfaceVariant, size = 20.dp,
            )
        }
    }
}
