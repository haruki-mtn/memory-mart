package jp.ac.memorymart.ui.market

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.BuildConfig
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.domain.ShelfMotifs
import jp.ac.memorymart.ui.components.BrandBlock
import jp.ac.memorymart.ui.components.illustration.IllustrationState
import jp.ac.memorymart.ui.components.illustration.PackageIllustration
import jp.ac.memorymart.ui.components.rememberBrandLogo
import jp.ac.memorymart.ui.shelf.popRes
import jp.ac.memorymart.ui.shelf.titleRes
import jp.ac.memorymart.ui.theme.MemoryMartTheme

private object AboutStyle {
    val edge = 16.dp
    val sectionGap = 32.dp
    val itemGap = 12.dp
    val maxContentWidth = 520.dp
}

private object AboutHeroStyle {
    const val logoWidthFraction = 0.5f
    val logoWidth = 191.dp
    val logoGap = 0.dp
    val titleGap = 4.dp
    val versionGap = 8.dp
    val titleSize = 36.sp
}

@Composable
internal fun MarketAboutScreen(onBack: () -> Unit) {
    val brand = stringResource(R.string.brand_name)
    Scaffold(topBar = { MarketPageBar(stringResource(R.string.market_about), onBack, centered = true) }) { padding ->
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            val maxLogoWidth = maxWidth * AboutHeroStyle.logoWidthFraction
            Column(
                Modifier.padding(horizontal = AboutStyle.edge)
                    .widthIn(max = AboutStyle.maxContentWidth).fillMaxWidth()
                    .padding(top = 20.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(AboutStyle.sectionGap),
            ) {
                AboutHero(maxLogoWidth)
                AboutSection(
                    R.string.market_about_label_about,
                    stringResource(R.string.market_about_heading_about, brand),
                ) {
                    AboutParagraph(R.string.market_about_intro)
                    AboutParagraph(R.string.market_about_price)
                    AboutParagraph(R.string.market_about_invite)
                }
                AboutSection(R.string.market_about_label_shelves, R.string.market_about_heading_shelves) {
                    MemoryCategory.entries.chunked(2).forEach { shelves ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AboutStyle.itemGap),
                        ) {
                            shelves.forEach { shelf -> AboutShelf(shelf, Modifier.weight(1f)) }
                        }
                    }
                }
                AboutSection(R.string.market_about_label_how_to, R.string.market_about_heading_how_to) {
                    AboutStep(1, R.string.market_about_step_browse, R.string.market_about_step_browse_body)
                    AboutStep(2, R.string.market_about_step_post, R.string.market_about_step_post_body)
                    AboutStep(3, R.string.market_about_step_react, R.string.market_about_step_react_body)
                }
                AboutSection(R.string.market_about_label_project, R.string.market_about_heading_project) {
                    Text(
                        stringResource(R.string.market_about_project_body, brand),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 1.5.em,
                    )
                }
                AboutSection(R.string.market_about_label_data, R.string.market_about_heading_data) {
                    AboutParagraph(R.string.market_about_local_data)
                    AboutParagraph(R.string.market_about_auth_data)
                }
                AboutSection(R.string.market_about_label_mockup, R.string.market_about_heading_mockup) {
                    AboutBullet(R.string.market_about_mockup_reset)
                    AboutBullet(R.string.market_about_mockup_fiction)
                }
            }
        }
    }
}

@Composable
private fun AboutHero(maxLogoWidth: Dp, showLogo: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().background(colors.surfaceVariant, MaterialTheme.shapes.medium).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandBlock(
            logo = rememberBrandLogo(showLogo),
            logoWidth = minOf(AboutHeroStyle.logoWidth, maxLogoWidth),
            titleSize = AboutHeroStyle.titleSize,
            logoGap = AboutHeroStyle.logoGap,
            titleGap = AboutHeroStyle.titleGap,
        )
        Spacer(Modifier.height(AboutHeroStyle.versionGap))
        Text(
            stringResource(R.string.market_about_version, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun AboutSection(@StringRes label: Int, @StringRes heading: Int, content: @Composable () -> Unit) =
    AboutSection(label, stringResource(heading), content)

@Composable
private fun AboutSection(@StringRes label: Int, heading: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(AboutStyle.itemGap)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            AboutLabel(label)
            Text(heading, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        content()
    }
}

@Composable
private fun AboutLabel(@StringRes label: Int) {
    Text(
        stringResource(label),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 2.sp,
    )
}

@Composable
private fun AboutParagraph(@StringRes text: Int, modifier: Modifier = Modifier) {
    Text(stringResource(text), modifier, style = MaterialTheme.typography.bodyMedium, lineHeight = 1.5.em)
}

@Composable
private fun AboutShelf(shelf: MemoryCategory, modifier: Modifier = Modifier) {
    Column(
        modifier.background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PackageIllustration(
            category = shelf,
            motif = ShelfMotifs.of(shelf).first().motif,
            state = IllustrationState.STOCKED,
            modifier = Modifier.size(72.dp),
        )
        Text(stringResource(shelf.titleRes()), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        Text(
            stringResource(shelf.popRes()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AboutStep(number: Int, @StringRes title: Int, @StringRes text: Int) {
    Row(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(AboutStyle.itemGap),
    ) {
        Box(
            Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(R.string.market_about_step_number, number), style = MaterialTheme.typography.titleMedium)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
            AboutParagraph(text)
        }
    }
}

@Composable
private fun AboutBullet(@StringRes text: Int) {
    Row {
        AboutParagraph(R.string.market_about_bullet)
        AboutParagraph(text, Modifier.weight(1f))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Preview(showBackground = true, widthDp = 320, heightDp = 800, name = "幅320dp")
@Preview(showBackground = true, widthDp = 320, heightDp = 800, fontScale = 1.3f, name = "フォント1.3倍")
@Composable
private fun MarketAboutPreview() {
    MemoryMartTheme { MarketAboutScreen(onBack = {}) }
}

@Preview(showBackground = true, widthDp = 360, name = "紹介ヒーロー・ロゴあり")
@Preview(showBackground = true, widthDp = 320, name = "紹介ヒーロー・幅320dp")
@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f, name = "紹介ヒーロー・幅320dp・フォント1.3倍")
@Composable
private fun AboutHeroPreview() {
    MemoryMartTheme {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val maxLogoWidth = maxWidth * AboutHeroStyle.logoWidthFraction
            Box(Modifier.padding(horizontal = AboutStyle.edge)) {
                AboutHero(maxLogoWidth)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f, name = "紹介ヒーロー・ロゴなし")
@Composable
private fun AboutHeroWithoutLogoPreview() {
    MemoryMartTheme {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            AboutHero(maxWidth * AboutHeroStyle.logoWidthFraction, showLogo = false)
        }
    }
}
