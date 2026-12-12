package jp.ac.memorymart.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.model.shelf
import jp.ac.memorymart.ui.preview.PreviewData
import jp.ac.memorymart.data.repository.CloudPosts
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import jp.ac.memorymart.ui.main.MarketGlyph
import jp.ac.memorymart.ui.main.MarketIcon
import jp.ac.memorymart.ui.main.MarketStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MarketHomeRoute(
    repository: PostRepository,
    onOpenPost: (MarketPost) -> Unit,
    onSearch: () -> Unit,
    resetFeed: Boolean = false,
    onFeedReset: () -> Unit = {},
    modifier: Modifier = Modifier,
    scrollToTop: Boolean = false,
    onScrolledToTop: () -> Unit = {},
) {
    val feed by repository.feed.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    val headerState = rememberTopAppBarState()
    val scope = rememberCoroutineScope()
    var category by rememberSaveable { mutableStateOf<MemoryCategory?>(null) }
    var refreshing by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(repository) { (repository as? CloudPosts)?.start() }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(60_000)
        }
    }

    LaunchedEffect(resetFeed) {
        if (resetFeed) {
            category = null
            gridState.requestScrollToItem(0)
            headerState.heightOffset = 0f
            headerState.contentOffset = 0f
            onFeedReset()
        }
    }

    LaunchedEffect(scrollToTop) {
        if (scrollToTop) {
            gridState.requestScrollToItem(0)
            headerState.heightOffset = 0f
            onScrolledToTop()
        }
    }

    val posts = remember(feed.posts, category) {
        feed.posts.filter { category == null || it.shelf == category }
    }
    MarketHomeScreen(
        posts = posts,
        likedIds = feed.likedIds,
        category = category,
        gridState = gridState,
        headerState = headerState,
        nowMillis = nowMillis,
        refreshing = refreshing,
        status = feed.status,
        refreshError = feed.refreshError,
        onSearch = onSearch,
        onCategorySelected = {
            if (category != it) {
                category = it
                gridState.requestScrollToItem(0)
            }
        },
        onOpenPost = onOpenPost,
        onToggleLike = repository::toggleLike,
        onRefresh = {
            if (!refreshing) {
                refreshing = true
                scope.launch {
                    try {
                        repository.refresh()
                        nowMillis = System.currentTimeMillis()
                    } finally {
                        refreshing = false
                    }
                }
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MarketHomeScreen(
    posts: List<MarketPost>,
    likedIds: Set<String>,
    category: MemoryCategory?,
    gridState: LazyGridState,
    headerState: TopAppBarState,
    nowMillis: Long,
    refreshing: Boolean,
    status: PostLoadStatus,
    refreshError: PostLoadStatus?,
    onSearch: () -> Unit,
    onCategorySelected: (MemoryCategory?) -> Unit,
    onOpenPost: (MarketPost) -> Unit,
    onToggleLike: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(state = headerState)
    val pullState = rememberPullToRefreshState()
    Column(modifier.nestedScroll(scrollBehavior.nestedScrollConnection)) {
        MarketHomeHeader(
            category = category,
            onSearch = onSearch,
            onCategorySelected = onCategorySelected,
            modifier = Modifier.fillMaxWidth().clipToBounds().layout { measurable, constraints ->
                val header = measurable.measure(constraints)
                headerState.heightOffsetLimit = -header.height.toFloat()
                val offset = headerState.heightOffset.roundToInt().coerceIn(-header.height, 0)
                layout(header.width, header.height + offset) {
                    header.placeRelative(0, offset)
                }
            },
        )
        if (refreshError != null) {
            val message = if (refreshError == PostLoadStatus.Unauthorized) refreshError.messageRes()
                else R.string.api_posts_refresh_failed
            Text(stringResource(message), Modifier.padding(horizontal = MarketStyle.horizontalPadding))
        }
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = refreshing,
                    modifier = Modifier.align(Alignment.TopCenter),
                    containerColor = MaterialTheme.colorScheme.surface,
                    color = MaterialTheme.colorScheme.secondary,
                )
            },
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = MarketStyle.horizontalPadding,
                    end = MarketStyle.horizontalPadding,
                    top = MarketStyle.cardGap,
                    bottom = MarketStyle.tabContentBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
                horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
            ) {
                items(posts, key = { it.id }) { post ->
                    val age = remember(post.postedAtMillis, nowMillis) {
                        TimeAgoFormatter.format(post.postedAtMillis, nowMillis)
                    }
                    MarketPostCard(
                        post = post,
                        liked = post.id in likedIds,
                        age = age,
                        onOpen = { onOpenPost(post) },
                        onToggleLike = { onToggleLike(post.id) },
                    )
                }
            }
            if (posts.isEmpty() || status != PostLoadStatus.Ready) {
                val noticeModifier = if (posts.isEmpty()) Modifier.align(Alignment.Center)
                    else Modifier.align(Alignment.BottomCenter).background(MaterialTheme.colorScheme.surface)
                if (!refreshing) PostReadMessage(status, onRefresh, noticeModifier)
            }
        }
    }
}

private object MarketHomeHeaderStyle {
    val topPadding = 8.dp
    val searchHeight = MarketStyle.minTouchTarget
    val searchToChips = 4.dp
    val chipHeight = 32.dp
    val chipHorizontalPadding = 12.dp
    val chipVerticalGap = (MarketStyle.minTouchTarget - chipHeight) / 2
    val chipSpacing = 8.dp
}

@Composable
private fun MarketHomeHeader(
    category: MemoryCategory?,
    onSearch: () -> Unit,
    onCategorySelected: (MemoryCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        MarketSearchPill(
            onClick = onSearch,
            modifier = Modifier.padding(
                start = MarketStyle.horizontalPadding,
                end = MarketStyle.horizontalPadding,
                top = MarketHomeHeaderStyle.topPadding,
            ),
        )
        Spacer(Modifier.height(MarketHomeHeaderStyle.searchToChips))
        MarketCategoryChips(category, onCategorySelected)
    }
}

@Composable
private fun MarketSearchPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = MarketHomeHeaderStyle.searchHeight)
            .clip(CircleShape).background(colors.surfaceVariant)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MarketGlyph(MarketIcon.SEARCH, colors.onSurfaceVariant, size = 20.dp)
        Text(
            text = stringResource(R.string.market_search_placeholder),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun MarketCategoryChips(selected: MemoryCategory?, onSelected: (MemoryCategory?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val options = listOf(null) + MemoryCategory.entries
    LazyRow(
        modifier = Modifier.selectableGroup(),
        contentPadding = PaddingValues(horizontal = MarketStyle.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(MarketHomeHeaderStyle.chipSpacing),
    ) {
        items(options.size) { index ->
            val category = options[index]
            val label = when (category) {
                null -> R.string.market_category_all
                MemoryCategory.DRINK -> R.string.market_category_drink
                MemoryCategory.SNACK -> R.string.market_category_snack
                MemoryCategory.CAN -> R.string.market_category_can
                MemoryCategory.DELIVERY -> R.string.market_category_delivery
            }
            val active = selected == category
            Box(
                modifier = Modifier.widthIn(min = MarketStyle.minTouchTarget)
                    .selectable(selected = active, role = Role.RadioButton, onClick = { onSelected(category) })
                    .padding(vertical = MarketHomeHeaderStyle.chipVerticalGap),
                contentAlignment = Alignment.Center,
            ) {
                val pill = Modifier.heightIn(min = MarketHomeHeaderStyle.chipHeight)
                Box(
                    modifier = (if (active) pill.background(colors.secondary, CircleShape)
                        else pill.border(1.dp, colors.outline, CircleShape))
                        .padding(horizontal = MarketHomeHeaderStyle.chipHorizontalPadding, vertical = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(label),
                        color = if (active) colors.surface else colors.onSurface,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "カテゴリ選択")
@Preview(showBackground = true, widthDp = 320, fontScale = 1.3f, name = "カテゴリ選択・フォント大")
@Composable
private fun MarketHeaderPreview() {
    MemoryMartTheme { MarketHomeHeader(MemoryCategory.DRINK, {}, {}) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun MarketHomePreview() {
    MemoryMartTheme {
        MarketHomeScreen(
            posts = PreviewData.posts + PreviewData.soldOut,
            likedIds = emptySet(),
            category = null,
            gridState = rememberLazyGridState(),
            headerState = rememberTopAppBarState(),
            nowMillis = PreviewData.drink.postedAtMillis,
            refreshing = false,
            status = PostLoadStatus.Ready,
            refreshError = null,
            onSearch = {},
            onCategorySelected = {},
            onOpenPost = {},
            onToggleLike = {},
            onRefresh = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
