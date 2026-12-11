package jp.ac.memorymart.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Ink,
    onPrimary = PaperWhite,
    secondary = Accent,
    onSecondary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = PaperWhite,
    onSurface = Ink,
    surfaceVariant = Mist,
    onSurfaceVariant = InkMuted,
    outline = Line,
    outlineVariant = Line,
)

val MartShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(MartDimens.corner),
    large = RoundedCornerShape(MartDimens.corner),
    extraLarge = RoundedCornerShape(MartDimens.corner),
)

@Composable
fun MemoryMartTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = MartShapes,
        content = content,
    )
}
