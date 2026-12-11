package jp.ac.memorymart.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R

private object BrandStyle {
    const val logoResourceName = "logo_memory_mart"
    val titleWeight = FontWeight.Bold
    val titleLetterSpacing = (-0.5).sp
    val subtitleSize = 16.sp
    val minTitleSize = (subtitleSize.value + 1).sp
}

@Composable
internal fun rememberBrandLogo(showLogo: Boolean = true): Int {
    val context = LocalContext.current
    return remember(context, showLogo) {
        if (showLogo) {
            context.resources.getIdentifier(BrandStyle.logoResourceName, "drawable", context.packageName)
        } else {
            0
        }
    }
}

@Composable
internal fun BrandBlock(
    logo: Int,
    logoWidth: Dp,
    titleSize: TextUnit,
    logoGap: Dp,
    titleGap: Dp = 0.dp,
    logoModifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    subtitleModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val brand = stringResource(R.string.brand_name)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (logo != 0) {
            Image(
                painter = painterResource(logo),
                contentDescription = stringResource(R.string.entrance_logo_description, brand),
                modifier = logoModifier.width(logoWidth).heightIn(max = logoWidth),
                contentScale = ContentScale.Fit,
            )
            Spacer(Modifier.height(logoGap))
        }
        BasicText(
            text = brand,
            modifier = titleModifier.fillMaxWidth(),
            style = typography.headlineMedium.copy(
                color = colors.onSurface,
                fontSize = titleSize,
                lineHeight = TextUnit.Unspecified,
                letterSpacing = BrandStyle.titleLetterSpacing,
                fontWeight = BrandStyle.titleWeight,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = BrandStyle.minTitleSize, maxFontSize = titleSize),
        )
        Spacer(Modifier.height(titleGap))
        Text(
            stringResource(R.string.market_about_name),
            subtitleModifier,
            style = typography.bodyMedium,
            fontSize = BrandStyle.subtitleSize,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
