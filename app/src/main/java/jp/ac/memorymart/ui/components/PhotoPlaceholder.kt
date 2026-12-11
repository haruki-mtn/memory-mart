package jp.ac.memorymart.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.ui.theme.MartDimens
import jp.ac.memorymart.ui.theme.PaperWhite

/**
 * 写真のリソースがまだ無いときの枠。白から薄グレーの面に、キャプションを置く。
 */
@Composable
fun PhotoPlaceholder(
    caption: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(MartDimens.corner)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(PaperWhite, MaterialTheme.colorScheme.surfaceVariant),
                ),
            )
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = caption,
            modifier = Modifier.padding(horizontal = 24.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
