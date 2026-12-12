package jp.ac.memorymart.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.data.repository.InMemoryPostRepository
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.ui.home.PostReadMessage
import jp.ac.memorymart.domain.search.SearchFilter
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.ui.home.MarketPostCard
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.theme.MemoryMartTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val SEARCH_FADE_MILLIS = 200
private enum class SearchDialog { SORT, FILTER }

@Composable
internal fun SearchScreen(
    model: SearchViewModel,
    onOpenPost: (MarketPost) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val imeInsets = WindowInsets.ime
    val density = LocalDensity.current
    val landingScroll = rememberScrollState()
    val suggestionScroll = rememberScrollState()
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    var dialog by remember { mutableStateOf<SearchDialog?>(null) }

    fun closeKeyboard() {
        focusManager.clearFocus()
        keyboard?.hide()
    }

    fun submit(query: String) {
        if (model.submit(query)) {
            gridState.requestScrollToItem(0)
            closeKeyboard()
        }
    }

    fun goBack() {
        model.returnToLanding()
        closeKeyboard()
    }

    fun applyFilter(filter: SearchFilter) {
        if (filter != state.filter) gridState.requestScrollToItem(0)
        model.applyFilter(filter)
    }

    BackHandler(enabled = state.mode != SearchMode.LANDING && dialog == null, onBack = ::goBack)
    LaunchedEffect(model) {
        model.uiState.map { it.focusRequest }.distinctUntilChanged().filter { it }.collect {
            model.consumeFocusRequest()
            if (focusRequester.requestFocus()) {
                withFrameNanos { }
                keyboard?.show()
            }
        }
    }
    // The system can consume Back in the IME before it reaches BackHandler.
    LaunchedEffect(imeInsets, density, lifecycle) {
        var wasVisible = false
        snapshotFlow { imeInsets.getBottom(density) > 0 }.collect { visible ->
            if (wasVisible && !visible && lifecycle.currentState == Lifecycle.State.RESUMED &&
                model.dismissSuggestions()
            ) {
                focusManager.clearFocus()
            }
            wasVisible = visible
        }
    }
    LaunchedEffect(gridState.isScrollInProgress, state.mode) {
        if (state.mode == SearchMode.RESULTS && gridState.isScrollInProgress) closeKeyboard()
    }

    Column(modifier.imePadding()) {
        SearchField(
            query = state.query,
            mode = state.mode,
            onQueryChange = {
                model.editQuery(it)
                scope.launch { suggestionScroll.scrollTo(0) }
            },
            onSubmit = { submit(state.query) },
            onBack = ::goBack,
            onClear = model::returnToLanding,
            inputModifier = Modifier.focusRequester(focusRequester)
                .onFocusChanged { if (it.isFocused) model.focusQuery() },
        )
        val bodyAlpha = remember(state.mode) { Animatable(0f) }
        LaunchedEffect(bodyAlpha) { bodyAlpha.animateTo(1f, tween(SEARCH_FADE_MILLIS)) }
        Column(Modifier.weight(1f).graphicsLayer { alpha = bodyAlpha.value }) {
            when (state.mode) {
                SearchMode.LANDING -> {
                    if (state.status == PostLoadStatus.Unconfigured) {
                        PostReadMessage(state.status, model::retry, Modifier.align(Alignment.CenterHorizontally))
                    }
                    SearchLanding(
                        state, ::submit, model::removeHistory, model::clearHistory,
                        onCategory = {
                            model.selectCategory(it)
                            gridState.requestScrollToItem(0)
                            closeKeyboard()
                        },
                        scrollState = landingScroll,
                    )
                }
                SearchMode.SUGGEST -> SearchSuggestions(state.query, state.suggestions, ::submit, suggestionScroll)
                SearchMode.RESULTS -> {
                    SearchToolbar(
                        state.results.size, state.sort, state.filter.conditionCount,
                        onSort = { dialog = SearchDialog.SORT },
                        onFilter = { dialog = SearchDialog.FILTER },
                    )
                    SearchConditions(state.filter, ::applyFilter)
                    if (state.status != PostLoadStatus.Ready) {
                        PostReadMessage(state.status, model::retry, Modifier.align(Alignment.CenterHorizontally))
                        if (state.results.isNotEmpty()) {
                            SearchResultsGrid(state, gridState, onOpenPost, model::toggleLike)
                        }
                    } else if (state.results.isEmpty()) {
                        SearchEmptyResults(state.filter.conditionCount > 0) { applyFilter(SearchFilter()) }
                    } else {
                        SearchResultsGrid(state, gridState, onOpenPost, model::toggleLike)
                    }
                }
            }
        }
    }

    when (dialog) {
        SearchDialog.SORT -> SearchSortSheet(
            sort = state.sort,
            onSelect = {
                if (it != state.sort) gridState.requestScrollToItem(0)
                model.setSort(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        SearchDialog.FILTER -> SearchFilterSheet(
            state = state,
            onApply = {
                applyFilter(it)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

@Composable
private fun SearchResultsGrid(
    state: SearchUiState,
    gridState: LazyGridState,
    onOpenPost: (MarketPost) -> Unit,
    onToggleLike: (String) -> Unit,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            nowMillis = System.currentTimeMillis()
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = MarketStyle.horizontalPadding, end = MarketStyle.horizontalPadding,
            top = MarketStyle.cardGap, bottom = MarketStyle.tabContentBottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
        horizontalArrangement = Arrangement.spacedBy(MarketStyle.cardGap),
    ) {
        items(state.results, key = { it.id }) { post ->
            val age = remember(post.postedAtMillis, nowMillis) {
                TimeAgoFormatter.format(post.postedAtMillis, nowMillis)
            }
            MarketPostCard(
                post = post,
                liked = post.id in state.likedIds,
                age = age,
                onOpen = { onOpenPost(post) },
                onToggleLike = { onToggleLike(post.id) },
                hapticFeedback = false,
            )
        }
    }
}

@Composable
private fun SearchEmptyResults(canReset: Boolean, onReset: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(R.string.search_no_results),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.search_no_results_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (canReset) {
                TextButton(onClick = onReset, modifier = Modifier.heightIn(min = MarketStyle.minTouchTarget)) {
                    Text(stringResource(R.string.search_reset_conditions))
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 360)
@Composable
private fun SearchEmptyResultsPreview() = MemoryMartTheme { SearchEmptyResults(true) {} }

@Preview(showBackground = true, widthDp = 360, heightDp = 480)
@Composable
private fun SearchResultsGridPreview() = MemoryMartTheme {
    val results = remember { InMemoryPostRepository().feed.value.posts.take(2) }
    SearchResultsGrid(SearchUiState(results = results), rememberLazyGridState(), {}, {})
}
