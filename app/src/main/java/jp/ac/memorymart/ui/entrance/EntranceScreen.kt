package jp.ac.memorymart.ui.entrance

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.domain.model.DisplayName
import jp.ac.memorymart.ui.components.BrandBlock
import jp.ac.memorymart.ui.components.DashedRule
import jp.ac.memorymart.ui.components.MartButton
import jp.ac.memorymart.ui.components.printer.animationsRemoved
import jp.ac.memorymart.ui.components.rememberBrandLogo
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private object EntranceStyle {
    const val heroCenter = 0.45f
    const val titleWidth = 0.8f
    val titleSize = 40.sp
    val welcomeSize = 10.sp
    val welcomeLetterSpacing = 3.sp
    val ruleWidth = 120.dp
    val logoGap = 24.dp
    val ruleGap = 24.dp
    val welcomeGap = 12.dp
    val actionEdge = 24.dp
    val actionMaxWidth = 320.dp
    val actionHeight = 52.dp
    val actionGap = 12.dp
    val actionBottomInset = 48.dp
    val compactActionBottomInset = 24.dp
    val compactScreenHeight = 600.dp
    val revealOffset = 8.dp
    const val revealStagger = 80
    const val revealDuration = 300
    const val buttonRevealStep = 5
    const val totalRevealDuration = buttonRevealStep * revealStagger + revealDuration
}

private enum class EntranceSlot {
    Actions, FullHero, HeroWithoutWelcome, CompactHero, SmallestHero, ScrollableHero,
}

@Composable
internal fun EntranceRoute(auth: AuthRepository, configured: Boolean, onEnter: () -> Unit) {
    val user by auth.currentUser.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    val name = remember { TextFieldState() }
    var signingIn by remember { mutableStateOf(false) }
    var failedInput by remember { mutableStateOf<String?>(null) }

    EntranceScreen(
        displayNameInput = name.takeIf { configured && user == null },
        signingIn = signingIn,
        signInFailed = failedInput?.let { it.contentEquals(name.text) } == true,
        onEnter = {
            val input = name.text.toString()
            val submittedName = DisplayName.normalize(input)
            if (!configured || auth.currentUser.value != null) {
                onEnter()
            } else if (!signingIn && submittedName != null) {
                signingIn = true
                failedInput = null
                focus.clearFocus()
                scope.launch {
                    try {
                        if (auth.signIn(submittedName)) onEnter() else failedInput = input
                    } finally {
                        signingIn = false
                    }
                }
            }
        },
    )
}

@Composable
internal fun EntranceScreen(
    onEnter: () -> Unit,
    showLogo: Boolean = true,
    displayNameInput: TextFieldState? = null,
    signingIn: Boolean = false,
    signInFailed: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val logo = rememberBrandLogo(showLogo)
    val animate = !LocalInspectionMode.current && !animationsRemoved()
    val reveal = remember(animate) {
        Animatable(if (animate) 0f else EntranceStyle.totalRevealDuration.toFloat())
    }
    LaunchedEffect(reveal) {
        if (animate) {
            reveal.animateTo(
                EntranceStyle.totalRevealDuration.toFloat(),
                tween(EntranceStyle.totalRevealDuration, easing = LinearEasing),
            )
        }
    }
    val elapsed = remember(reveal) { { reveal.value } }

    BoxWithConstraints(Modifier.fillMaxSize().background(colors.surface).imePadding()) {
        val compact = maxHeight < EntranceStyle.compactScreenHeight
        val logoWidth = if (compact) EntranceLogoStyle.compactWidth else EntranceLogoStyle.width
        val bottomInset = if (compact) EntranceStyle.compactActionBottomInset else EntranceStyle.actionBottomInset
        SubcomposeLayout(Modifier.fillMaxSize().safeDrawingPadding()) { constraints ->
            val content = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
            val height = constraints.maxHeight
            val maxLogoWidth = (constraints.maxWidth - 2 * EntranceLogoStyle.minSideMargin.roundToPx())
                .coerceAtLeast(0).toDp()
            // キーボードで表示領域が縮んでも、入力欄を同じスロットに保つ。
            val actions = subcompose(EntranceSlot.Actions) {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    EntranceActions(displayNameInput, signingIn, signInFailed, onEnter, elapsed)
                }
            }.single().measure(content.copy(maxHeight = height))
            // 先に操作欄の実測高を確保し、残りの領域で見出しの構成を選ぶ。
            val remainingHeight = height - actions.height
            val bottomSpace = minOf(bottomInset.roundToPx(), remainingHeight.coerceAtLeast(0))
            val actionsTop = remainingHeight - bottomSpace
            val heroSpace = actionsTop.coerceAtLeast(0)
            val preferredGap = EntranceStyle.ruleGap.roundToPx()
            val preferredHeroHeight = heroSpace - preferredGap * 2
            fun measureHero(slot: EntranceSlot, width: Dp, showWelcome: Boolean = false) =
                subcompose(slot) {
                    EntranceHero(logo, elapsed, minOf(width, maxLogoWidth), showWelcome)
                }.single().measure(content)

            var hero = measureHero(EntranceSlot.FullHero, logoWidth, showWelcome = true)
            if (hero.height > preferredHeroHeight) {
                hero = measureHero(EntranceSlot.HeroWithoutWelcome, logoWidth)
            }
            if (hero.height > preferredHeroHeight && logo != 0 && !compact) {
                hero = measureHero(EntranceSlot.CompactHero, EntranceLogoStyle.compactWidth)
            }
            if (hero.height > preferredHeroHeight && logo != 0) {
                hero = measureHero(EntranceSlot.SmallestHero, EntranceLogoStyle.minimumWidth)
            }
            if (hero.height > heroSpace) {
                hero = subcompose(EntranceSlot.ScrollableHero) {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        EntranceHero(
                            logo, elapsed, minOf(EntranceLogoStyle.minimumWidth, maxLogoWidth), showWelcome = false,
                        )
                    }
                }.single().measure(content.copy(maxHeight = heroSpace))
            }
            val gap = minOf(preferredGap, (heroSpace - hero.height) / 2)
            val heroTop = (height * EntranceStyle.heroCenter - hero.height / 2f).roundToInt()
                .coerceIn(gap, heroSpace - gap - hero.height)
            layout(constraints.maxWidth, height) {
                hero.placeRelative((constraints.maxWidth - hero.width) / 2, heroTop)
                actions.placeRelative((constraints.maxWidth - actions.width) / 2, actionsTop)
            }
        }
    }
}

@Composable
private fun EntranceHero(logo: Int, elapsed: () -> Float, logoWidth: Dp, showWelcome: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BrandBlock(
            logo = logo,
            logoWidth = logoWidth,
            titleSize = EntranceStyle.titleSize,
            logoGap = EntranceStyle.logoGap,
            logoModifier = Modifier.entranceReveal(elapsed, 0),
            titleModifier = Modifier.fillMaxWidth(EntranceStyle.titleWidth).entranceReveal(elapsed, 1),
            subtitleModifier = Modifier.entranceReveal(elapsed, 2),
        )
        if (showWelcome) {
            Spacer(Modifier.height(EntranceStyle.ruleGap))
            DashedRule(Modifier.width(EntranceStyle.ruleWidth).entranceReveal(elapsed, 3))
            Spacer(Modifier.height(EntranceStyle.welcomeGap))
            Text(
                stringResource(R.string.entrance_welcome_label),
                Modifier.entranceReveal(elapsed, 4),
                fontFamily = FontFamily.Monospace,
                fontSize = EntranceStyle.welcomeSize,
                letterSpacing = EntranceStyle.welcomeLetterSpacing,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EntranceActions(
    displayNameInput: TextFieldState?,
    signingIn: Boolean,
    signInFailed: Boolean,
    onEnter: () -> Unit,
    elapsed: () -> Float,
) {
    val name = displayNameInput?.text?.toString()
    val validName = name?.let(DisplayName::normalize) != null
    Column(
        Modifier.padding(horizontal = EntranceStyle.actionEdge)
            .widthIn(max = EntranceStyle.actionMaxWidth).fillMaxWidth()
            .entranceReveal(elapsed, EntranceStyle.buttonRevealStep),
        verticalArrangement = Arrangement.spacedBy(EntranceStyle.actionGap),
    ) {
        if (displayNameInput != null) {
            OutlinedTextField(
                state = displayNameInput,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.account_display_name)) },
                supportingText = { Text(stringResource(R.string.entrance_display_name_hint, DisplayName.maxLength)) },
                lineLimits = TextFieldLineLimits.SingleLine,
                enabled = !signingIn,
                isError = name.orEmpty().isNotBlank() && !validName,
            )
            Text(
                stringResource(R.string.entrance_account_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (signInFailed) {
            Text(
                stringResource(R.string.account_anonymous_error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        val enter = stringResource(if (signingIn) R.string.entrance_signing_in else R.string.entrance_enter)
        MartButton(
            text = enter,
            onClick = onEnter,
            enabled = !signingIn && (displayNameInput == null || validName),
            modifier = Modifier.height(EntranceStyle.actionHeight).semantics { contentDescription = enter },
        )
    }
}

private fun Modifier.entranceReveal(elapsed: () -> Float, step: Int): Modifier = graphicsLayer {
    val fraction = ((elapsed() - step * EntranceStyle.revealStagger) / EntranceStyle.revealDuration)
        .coerceIn(0f, 1f)
    val progress = LinearOutSlowInEasing.transform(fraction)
    alpha = progress
    translationY = (1f - progress) * EntranceStyle.revealOffset.toPx()
}

@Preview(showBackground = true, widthDp = 360, name = "入店ヒーロー・ロゴあり")
@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f, name = "入店ヒーロー・幅320dp・フォント1.3倍")
@Composable
private fun EntranceBrandPreview() {
    MemoryMartTheme {
        EntranceHero(
            rememberBrandLogo(),
            { EntranceStyle.totalRevealDuration.toFloat() },
            EntranceLogoStyle.width,
            showWelcome = false,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "通常・ロゴあり")
@Preview(showBackground = true, widthDp = 320, heightDp = 800, name = "幅320dp")
@Preview(showBackground = true, widthDp = 360, heightDp = 560, name = "高さ560dp")
@Preview(showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f, name = "フォント1.3倍")
@Preview(showBackground = true, widthDp = 320, heightDp = 560, fontScale = 1.3f, name = "幅320dp・高さ560dp・フォント1.3倍")
@Composable
private fun EntranceScreenPreview() {
    MemoryMartTheme { EntranceScreen(onEnter = {}, displayNameInput = remember { TextFieldState() }) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "表示名設定済み")
@Composable
private fun EntranceReturningPreview() {
    MemoryMartTheme { EntranceScreen(onEnter = {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "ロゴなし")
@Preview(showBackground = true, widthDp = 320, heightDp = 560, fontScale = 1.3f, name = "ロゴなし・フォント1.3倍")
@Composable
private fun EntranceNoLogoPreview() {
    MemoryMartTheme { EntranceScreen(onEnter = {}, showLogo = false) }
}
