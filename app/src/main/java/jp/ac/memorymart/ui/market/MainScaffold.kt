package jp.ac.memorymart.ui.market

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import jp.ac.memorymart.R
import jp.ac.memorymart.ui.navigation.Routes
import jp.ac.memorymart.ui.theme.LikeRed
import jp.ac.memorymart.ui.theme.MemoryMartTheme

internal enum class MarketTab(val route: String, @param:StringRes val label: Int, val icon: MarketIcon) {
    HOME(Routes.Home, R.string.market_home, MarketIcon.HOME),
    SEARCH(Routes.Search, R.string.market_search, MarketIcon.SEARCH),
    NOTICES(Routes.Notices, R.string.market_notices, MarketIcon.BELL),
    PROFILE(Routes.Profile, R.string.market_profile, MarketIcon.PERSON),
}

internal fun NavDestination.marketTab(): MarketTab? =
    MarketTab.entries.firstOrNull { tab -> hierarchy.any { it.route == tab.route } }

@Composable
internal fun marketTabContentModifier(): Modifier = Modifier
    .fillMaxSize()
    .background(MaterialTheme.colorScheme.surface)
    .windowInsetsPadding(ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
    .padding(bottom = MarketStyle.barHeight)
    .consumeWindowInsets(PaddingValues(bottom = MarketStyle.barHeight))

@Composable
internal fun MainScaffold(
    selectedTab: MarketTab?,
    onTabSelected: (MarketTab) -> Unit,
    onNewPost: () -> Unit,
    unreadCount: Int,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        content()
        if (selectedTab != null) {
            MarketNavigationBar(
                selectedTab, onTabSelected, onNewPost, unreadCount,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun MarketNavigationBar(
    selectedTab: MarketTab,
    onTabSelected: (MarketTab) -> Unit,
    onNewPost: () -> Unit,
    unreadCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val raisedHeight = MarketStyle.barOverhang + MarketStyle.newPostRim
    val centerWidth = MarketStyle.newPostSize + MarketStyle.newPostRim * 2
    val horizontalInsets = ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Horizontal)
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().padding(top = raisedHeight).background(colors.surface)) {
            HorizontalDivider(color = colors.outline)
            Row(
                modifier = Modifier.fillMaxWidth()
                    .windowInsetsPadding(horizontalInsets)
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .height(MarketStyle.barHeight)
                    .selectableGroup(),
            ) {
                MarketTab.entries.forEachIndexed { index, tab ->
                    if (index == 2) Spacer(Modifier.width(centerWidth))
                    val active = tab == selectedTab
                    val tint = if (active) colors.secondary else colors.onSurfaceVariant
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight()
                            .selectable(selected = active, role = Role.Tab, onClick = { onTabSelected(tab) }),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                    ) {
                        Box(Modifier.size(24.dp)) {
                            MarketGlyph(tab.icon, tint)
                            if (tab == MarketTab.NOTICES && unreadCount > 0) {
                                MarketUnreadBadge(
                                    unreadCount,
                                    Modifier.matchParentSize()
                                        .wrapContentSize(Alignment.TopStart, unbounded = true)
                                        .offset(x = 16.dp, y = (-4).dp),
                                )
                            }
                        }
                        MarketBarLabel(stringResource(tab.label), tint)
                    }
                }
            }
        }
        val label = stringResource(R.string.market_new_post)
        Box(
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(horizontalInsets),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(Modifier.background(colors.surface, CircleShape).padding(MarketStyle.newPostRim)) {
                Surface(
                    onClick = onNewPost,
                    modifier = Modifier.size(MarketStyle.newPostSize).semantics { role = Role.Button },
                    color = colors.secondary,
                    contentColor = colors.surface,
                    shape = CircleShape,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MarketGlyph(MarketIcon.ADD, colors.surface)
                        MarketBarLabel(label, colors.surface)
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketBarLabel(label: String, color: Color) {
    BasicText(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
            color = color, fontSize = 11.sp, lineHeight = 14.sp, textAlign = TextAlign.Center,
        ),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 5.sp, maxFontSize = 11.sp),
    )
}

@Composable
private fun MarketUnreadBadge(count: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.market_notice_badge, count)
    Badge(
        modifier = modifier.semantics { contentDescription = description },
        containerColor = LikeRed,
        contentColor = MaterialTheme.colorScheme.surface,
    ) {
        Text(
            if (count > 9) stringResource(R.string.market_notice_badge_max) else count.toString(),
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 104, name = "通常")
@Preview(showBackground = true, widthDp = 320, heightDp = 104, fontScale = 1.3f, name = "フォント大")
@Composable
private fun MarketNavigationPreview() {
    MemoryMartTheme { MainScaffold(MarketTab.HOME, {}, {}, unreadCount = 0) {} }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 104, name = "未読バッジ")
@Composable
private fun MarketNavigationBadgePreview() {
    MemoryMartTheme { MainScaffold(MarketTab.NOTICES, {}, {}, unreadCount = 10) {} }
}
