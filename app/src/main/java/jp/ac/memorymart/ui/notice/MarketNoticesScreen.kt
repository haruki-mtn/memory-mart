package jp.ac.memorymart.ui.notice

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.AppNotification
import jp.ac.memorymart.domain.model.NotificationKind
import jp.ac.memorymart.domain.model.NotificationScope
import jp.ac.memorymart.data.sample.SampleNotifications
import jp.ac.memorymart.domain.format.NotificationFormatter
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.ui.theme.LikeRed
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.detail.rememberMarketTime
import jp.ac.memorymart.ui.home.ageLabel
import jp.ac.memorymart.ui.home.SellerAvatar
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.profile.MarketEmptyState
import jp.ac.memorymart.ui.profile.MarketTabHeading

@Composable
internal fun MarketNoticesScreen(
    forMe: List<AppNotification>,
    official: List<AppNotification>,
    onReadAll: (NotificationScope) -> Unit,
    onOpenNotice: (AppNotification) -> Unit,
    modifier: Modifier = Modifier,
) {
    var scope by rememberSaveable { mutableStateOf(NotificationScope.FOR_ME) }
    val forMeScroll = rememberLazyListState()
    val officialScroll = rememberLazyListState()
    val isForMe = scope == NotificationScope.FOR_ME
    val notices = if (isForMe) forMe else official
    val now = rememberMarketTime()
    Column(modifier) {
        MarketTabHeading(stringResource(R.string.market_notices)) {
            TextButton(
                onClick = { onReadAll(scope) },
                enabled = notices.any { !it.isRead },
                modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
            ) { Text(stringResource(R.string.market_notice_read_all)) }
        }
        NoticeTabs(scope, forMe.any { !it.isRead }, official.any { !it.isRead }) { scope = it }
        if (notices.isEmpty()) {
            MarketEmptyState(stringResource(R.string.market_notice_empty), Modifier.weight(1f).fillMaxWidth())
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                state = if (isForMe) forMeScroll else officialScroll,
                contentPadding = PaddingValues(bottom = MarketStyle.tabContentBottomPadding),
            ) {
                items(notices, key = { it.id }) { notice ->
                    NoticeRow(notice, now, onOpen = { onOpenNotice(notice) })
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoticeTabs(
    scope: NotificationScope,
    forMeUnread: Boolean,
    officialUnread: Boolean,
    onSelect: (NotificationScope) -> Unit,
) {
    TabRow(selectedTabIndex = scope.ordinal, containerColor = MaterialTheme.colorScheme.surface) {
        NotificationScope.entries.forEach { tab ->
            val forMe = tab == NotificationScope.FOR_ME
            Tab(
                selected = scope == tab,
                onClick = { onSelect(tab) },
                modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget),
                text = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(if (forMe) R.string.market_notice_for_me else R.string.market_official))
                        if (if (forMe) forMeUnread else officialUnread) UnreadDot()
                    }
                },
            )
        }
    }
}

@Composable
private fun UnreadDot() {
    val label = stringResource(R.string.market_notice_unread)
    Box(Modifier.size(7.dp).background(LikeRed, CircleShape).semantics { contentDescription = label })
}

@Composable
private fun NoticeRow(notice: AppNotification, nowMillis: Long, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val official = notice.kind == NotificationKind.OFFICIAL
    val detail = stringResource(R.string.market_notice_detail)
    val headline = if (official) noticeTitle(notice) else NotificationFormatter.headline(
        notice, stringResource(R.string.market_notice_like), stringResource(R.string.market_notice_comment),
    )
    Row(
        Modifier.fillMaxWidth().heightIn(min = MarketStyle.minTouchTarget)
            .background(if (notice.isRead) colors.surface else colors.secondary.copy(alpha = 0.08f))
            .clickable(role = Role.Button, onClickLabel = if (official) detail else null, onClick = onOpen)
            .padding(horizontal = MarketStyle.horizontalPadding, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SellerAvatar(notice.actor)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(headline, style = MaterialTheme.typography.bodyMedium, maxLines = if (official) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (notice.kind == NotificationKind.COMMENT) {
                Text(notice.body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Text(ageLabel(TimeAgoFormatter.format(notice.postedAtMillis, nowMillis)),
                style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant,
            )
        }
        if (!notice.isRead) UnreadDot()
    }
}

@Composable
internal fun MarketNoticeDetailScreen(notice: AppNotification, onBack: () -> Unit) {
    Scaffold(topBar = { MarketPageBar(stringResource(R.string.market_notice_detail), onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState()).padding(MarketStyle.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(noticeTitle(notice), style = MaterialTheme.typography.headlineSmall)
            Text(NotificationFormatter.date(notice.postedAtMillis), color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(notice.body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun noticeTitle(notice: AppNotification): String {
    val title = notice.titleWithBrand ?: return notice.title
    return stringResource(title, stringResource(R.string.brand_name))
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketNoticesPreview() {
    MemoryMartTheme {
        val (official, forMe) = SampleNotifications.create(System.currentTimeMillis(), true)
            .partition { it.kind == NotificationKind.OFFICIAL }
        MarketNoticesScreen(forMe, official, {}, {})
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun MarketNoticeDetailPreview() {
    MemoryMartTheme { MarketNoticeDetailScreen(SampleNotifications.create(0, false).first(), onBack = {}) }
}
