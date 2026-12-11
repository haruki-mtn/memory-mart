package jp.ac.memorymart.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.model.MarketPost
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.NotificationKind
import jp.ac.memorymart.data.repository.NotificationRepository
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.SearchHistoryRepository
import jp.ac.memorymart.data.sample.SamplePosts
import jp.ac.memorymart.domain.PostSearchEngine
import jp.ac.memorymart.ui.market.MarketHomeRoute
import jp.ac.memorymart.ui.market.MarketNoticesScreen
import jp.ac.memorymart.ui.market.MarketProfileScreen
import jp.ac.memorymart.ui.market.MarketTab
import jp.ac.memorymart.ui.market.marketTab
import jp.ac.memorymart.ui.market.marketTabContentModifier
import jp.ac.memorymart.ui.market.search.SearchScreen
import jp.ac.memorymart.ui.market.search.SearchViewModel
import jp.ac.memorymart.ui.shelf.chipRes

internal const val RESET_MARKET_HOME = "resetMarketHome"
private const val SCROLL_MARKET_HOME_TO_TOP = "scrollMarketHomeToTop"
private const val TAB_FADE_MILLIS = 150
private const val REQUEST_SEARCH_FOCUS = "requestSearchFocus"
private val companionQuestion = Regex("誰と|誰かと|何人で|家族は何人")

internal fun NavHostController.selectMarketTab(tab: MarketTab) {
    val currentTab = currentDestination?.marketTab()
    when {
        tab == MarketTab.HOME && currentTab == tab -> {
            currentBackStackEntry?.savedStateHandle?.set(SCROLL_MARKET_HOME_TO_TOP, true)
        }
        tab == MarketTab.HOME -> popBackStack(Routes.Home, inclusive = false, saveState = true)
        currentTab != tab -> navigate(tab.route) {
            popUpTo(Routes.Home) { saveState = true }
            restoreState = true
            launchSingleTop = true
        }
    }
}

internal fun NavGraphBuilder.marketGraph(
    navController: NavHostController,
    posts: PostRepository,
    searchHistory: SearchHistoryRepository,
    notifications: NotificationRepository,
    auth: AuthRepository,
    cloudEnabled: Boolean,
    selectTab: (MarketTab) -> Unit,
    onMissingNoticePost: () -> Unit,
) {
    val openPost: (MarketPost) -> Unit = navController::openMarketPost

    navigation(
        startDestination = Routes.Home,
        route = Routes.Market,
        enterTransition = {
            if (initialState.destination.marketTab() != null && targetState.destination.marketTab() != null) {
                fadeIn(tween(TAB_FADE_MILLIS))
            } else null
        },
        exitTransition = {
            if (initialState.destination.marketTab() != null && targetState.destination.marketTab() != null) {
                fadeOut(tween(TAB_FADE_MILLIS))
            } else null
        },
    ) {
        composable(Routes.Home) { entry ->
            val resetFeed by entry.savedStateHandle.getStateFlow(RESET_MARKET_HOME, false).collectAsStateWithLifecycle()
            val scrollToTop by entry.savedStateHandle.getStateFlow(SCROLL_MARKET_HOME_TO_TOP, false)
                .collectAsStateWithLifecycle()
            MarketHomeRoute(
                repository = posts,
                modifier = marketTabContentModifier(),
                onOpenPost = openPost,
                resetFeed = resetFeed,
                onFeedReset = { entry.savedStateHandle[RESET_MARKET_HOME] = false },
                onSearch = {
                    entry.savedStateHandle[REQUEST_SEARCH_FOCUS] = true
                    selectTab(MarketTab.SEARCH)
                },
                scrollToTop = scrollToTop,
                onScrolledToTop = { entry.savedStateHandle[SCROLL_MARKET_HOME_TO_TOP] = false },
            )
        }
        composable(Routes.Search) { entry ->
            val categoryNames = MemoryCategory.entries.associateWith { stringResource(it.chipRes()) }
            val factory = remember(categoryNames) {
                viewModelFactory {
                    initializer {
                        SearchViewModel(posts, searchHistory, PostSearchEngine(categoryNames) { post ->
                            recordedCompanions(post, posts)
                        })
                    }
                }
            }
            val model: SearchViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
            LaunchedEffect(entry) {
                val home = navController.getBackStackEntry(Routes.Home)
                if (home.savedStateHandle.remove<Boolean>(REQUEST_SEARCH_FOCUS) == true) model.requestFocus()
            }
            SearchScreen(model, openPost, marketTabContentModifier())
        }
        composable(Routes.Notices) {
            val forMeFlow = remember(notifications) { notifications.observeForMe() }
            val officialFlow = remember(notifications) { notifications.observeOfficial() }
            val forMe by forMeFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            val official by officialFlow.collectAsStateWithLifecycle(initialValue = emptyList())
            MarketNoticesScreen(
                forMe = forMe,
                official = official,
                onReadAll = notifications::markAllRead,
                onOpenNotice = { notice ->
                    notifications.markRead(notice.id)
                    if (notice.kind == NotificationKind.OFFICIAL) {
                        navController.navigate(Routes.notice(notice.id))
                    } else {
                        val post = notice.postId?.let(posts::getPost)
                        when {
                            post == null -> onMissingNoticePost()
                            notice.kind == NotificationKind.COMMENT -> navController.navigate(Routes.comments(post.id))
                            else -> openPost(post)
                        }
                    }
                },
                modifier = marketTabContentModifier(),
            )
        }
        composable(Routes.Profile) {
            val feed by posts.feed.collectAsStateWithLifecycle()
            val user by auth.currentUser.collectAsStateWithLifecycle()
            val myPosts = remember(feed.posts, feed.me.id) { feed.posts.filter { it.seller.id == feed.me.id } }
            val login: () -> Unit = { navController.navigate(Routes.Auth) { launchSingleTop = true } }
            val status = stringResource(when {
                !cloudEnabled -> R.string.market_cloud_unavailable
                user != null -> R.string.market_profile_signed_in
                else -> R.string.market_profile_guest
            })
            MarketProfileScreen(
                seller = feed.me,
                status = status,
                postCount = myPosts.size,
                receivedLikes = myPosts.sumOf { it.likeCount },
                likedCount = feed.likedIds.size,
                onOpenSeller = { navController.navigate(Routes.seller(feed.me.id)) },
                onLogin = login.takeIf { cloudEnabled && user == null },
                onPosts = { navController.navigate(Routes.MyPosts) },
                onLikes = { navController.navigate(Routes.LikedPosts) },
                onAccount = {
                    if (auth.currentUser.value == null) login()
                    else navController.navigate(Routes.Account) { launchSingleTop = true }
                },
                onAbout = { navController.navigate(Routes.About) },
                modifier = marketTabContentModifier(),
            )
        }
    }
}

private fun recordedCompanions(post: MarketPost, posts: PostRepository): List<String> {
    if (!post.seller.isOfficial) {
        return listOfNotNull((posts.getRecord(post.id) ?: SamplePosts.record(post.id))?.companions)
    }
    return post.memory.dialogue
        .filter { it.hasRecord && companionQuestion.containsMatchIn(it.question) }
        .map { it.answer }
}

