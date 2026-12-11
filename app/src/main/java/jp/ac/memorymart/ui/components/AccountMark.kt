package jp.ac.memorymart.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R

/** 棚の右上に置く、小さな人型。ログイン中は塗り、ログアウト中は線。 */
@Composable
fun AccountMark(
    signedIn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (signedIn) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val description = stringResource(
        if (signedIn) R.string.account_mark_in else R.string.account_mark_out,
    )
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            val style = if (signedIn) Fill else stroke
            drawCircle(
                color = tint,
                radius = size.minDimension * 0.16f,
                center = Offset(size.width / 2f, size.height * 0.30f),
                style = style,
            )
            drawArc(
                color = tint,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = signedIn,
                topLeft = Offset(size.width * 0.10f, size.height * 0.48f),
                size = Size(size.width * 0.80f, size.height * 0.78f),
                style = style,
            )
        }
    }
}
