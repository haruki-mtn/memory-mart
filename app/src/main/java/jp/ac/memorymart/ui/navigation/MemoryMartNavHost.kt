package jp.ac.memorymart.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import jp.ac.memorymart.R
import jp.ac.memorymart.di.AppGraph
import jp.ac.memorymart.data.media.PhotoStore
import jp.ac.memorymart.data.repository.CloudPosts
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.domain.model.toMemory
import jp.ac.memorymart.session.SessionViewModel
import jp.ac.memorymart.ui.auth.AccountRoute
import jp.ac.memorymart.ui.detail.MissingMemoryScreen
import jp.ac.memorymart.ui.dialogue.AiDialogueRoute
import jp.ac.memorymart.ui.components.LocalCloudPosts
import jp.ac.memorymart.ui.entrance.EntranceRoute
import jp.ac.memorymart.ui.main.MainScaffold
import jp.ac.memorymart.ui.main.MarketStyle
import jp.ac.memorymart.ui.main.marketTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ENTER_MILLIS = 300
private const val EXIT_MILLIS = 250

private fun marketDetailBackLabel(previousRoute: String?): Int = when {
    previousRoute == Routes.Search -> R.string.search_back_to_results
    previousRoute == Routes.Home -> R.string.market_back
    else -> R.string.auth_back
}

private fun memoryRouteArguments() = listOf(
    navArgument("id") { type = NavType.StringType },
)

@Composable
fun MemoryMartApp(session: SessionViewModel) {
    val state by session.uiState.collectAsStateWithLifecycle()
    val posts = AppGraph.posts
    val notifications = AppGraph.notifications
    val unreadFlow = remember(notifications) { notifications.observeUnreadCount() }
    val unreadCount = unreadFlow.collectAsStateWithLifecycle(initialValue = 0)
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext
    val photoStore = remember(context) { PhotoStore(context) }
    val marketSnackbar = remember { SnackbarHostState() }
    val marketScope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.post_deleted)
    val missingNoticePost = stringResource(R.string.market_notice_deleted)
    LaunchedEffect(photoStore) { withContext(Dispatchers.IO) { photoStore.cleanPreviousSessions() } }
    val postingError = stringResource(R.string.market_cloud_unavailable)
    val signedInUser by AppGraph.auth.currentUser.collectAsStateWithLifecycle()
    val openNewPost: () -> Unit = {
        if (AppGraph.auth.currentUser.value != null) {
            navController.navigate(Routes.NewPost) { launchSingleTop = true }
        } else if (!AppGraph.firebaseEnabled) {
            marketScope.launch { marketSnackbar.showSnackbar(postingError) }
        }
    }

    var handledReturn by remember { mutableIntStateOf(state.returnToEntranceCount) }
    LaunchedEffect(state.returnToEntranceCount) {
        if (state.returnToEntranceCount != handledReturn) {
            handledReturn = state.returnToEntranceCount
            val found = navController.popBackStack(Routes.Entrance, inclusive = false)
            if (!found) {
                navController.navigate(Routes.Entrance) {
                    launchSingleTop = true
                }
            }
        }
    }

    val current by navController.currentBackStackEntryAsState()
    val route = current?.destination?.route
    var selectedTab by remember(navController) { mutableStateOf(navController.currentDestination?.marketTab()) }
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            selectedTab = destination.marketTab()
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }
    LaunchedEffect(route, signedInUser?.uid) {
        if (route != null && route != Routes.Entrance &&
            AppGraph.firebaseEnabled && AppGraph.auth.currentUser.value == null
        ) {
            navController.popBackStack(Routes.Entrance, inclusive = false)
            return@LaunchedEffect
        }
        if (route != null && route != Routes.Entrance && route != Routes.Account) {
            (posts as? CloudPosts)?.start()
        }
        session.setWatching(route != null && route != Routes.Entrance)
    }

    val marketContent: @Composable () -> Unit = {
        MainScaffold(
            selectedTab = selectedTab,
            onTabSelected = navController::selectMarketTab,
            onNewPost = openNewPost,
            unreadCount = unreadCount.value,
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.Entrance,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    fadeIn(tween(ENTER_MILLIS)) + slideInHorizontally(tween(ENTER_MILLIS)) { it / 8 }
                },
                exitTransition = { fadeOut(tween(EXIT_MILLIS)) },
                popEnterTransition = { fadeIn(tween(ENTER_MILLIS)) },
                popExitTransition = {
                    fadeOut(tween(EXIT_MILLIS)) + slideOutHorizontally(tween(EXIT_MILLIS)) { it / 8 }
                },
            ) {
                composable(Routes.Entrance) {
                    BlockSystemBack()
                    EntranceRoute(
                        auth = AppGraph.auth,
                        configured = AppGraph.firebaseEnabled,
                        onEnter = { navController.navigate(Routes.Market) { launchSingleTop = true } },
                    )
                }
                marketGraph(
                    navController, AppGraph.posts, AppGraph.searchHistory, notifications,
                    AppGraph.auth, AppGraph.firebaseEnabled, navController::selectMarketTab,
                    onMissingNoticePost = { marketScope.launch { marketSnackbar.showSnackbar(missingNoticePost) } },
                )
                marketPostDestinations(navController, AppGraph.posts, photoStore, AppGraph.auth)
                marketDetailDestinations(navController, AppGraph.posts, AppGraph.comments)
                marketProfileDestinations(navController, AppGraph.posts, notifications, openNewPost)
                composable(Routes.Memory, arguments = memoryRouteArguments()) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val backLabelRes = remember(entry) {
                        marketDetailBackLabel(navController.previousBackStackEntry?.destination?.route)
                    }
                    MarketPostDetailRoute(
                        id = id,
                        posts = AppGraph.posts,
                        navController = navController,
                        backLabel = stringResource(backLabelRes),
                        onDeleted = {
                            if (navController.currentBackStackEntry == entry) {
                                navController.popBackStack()
                                marketScope.launch { marketSnackbar.showSnackbar(deletedMessage) }
                            }
                        },
                    )
                }
                composable(Routes.Dialogue, arguments = memoryRouteArguments()) { entry ->
                    val id = entry.arguments?.getString("id").orEmpty()
                    val feed by posts.feed.collectAsStateWithLifecycle()
                    val post = (feed.posts.firstOrNull { it.id == id } ?: feed.searchedPosts[id])
                        ?.takeUnless { it.isSoldOut }
                    if (post == null && feed.status != PostLoadStatus.Ready) {
                        MarketMissingDetail(feed.status, posts, { navController.popBackStack() }, stringResource(R.string.market_back))
                    } else if (post == null) {
                        MissingMemoryScreen(
                            onBack = { navController.popBackStack() },
                            backLabel = stringResource(R.string.market_back),
                        )
                    } else {
                        key(post.remote?.sessionRevision) {
                            val owner = if (post.remote == null) entry else remember {
                                object : ViewModelStoreOwner {
                                    override val viewModelStore = ViewModelStore()
                                }
                            }
                            if (post.remote != null) DisposableEffect(owner) {
                                onDispose { owner.viewModelStore.clear() }
                            }
                            AiDialogueRoute(
                                memory = post.toMemory(),
                                provider = AppGraph.marketDialogue,
                                onBack = { navController.popBackStack() },
                                owner = owner,
                            )
                        }
                    }
                }
                composable(Routes.SoldOut, arguments = memoryRouteArguments()) { entry ->
                    MarketSoldOutRoute(
                        id = entry.arguments?.getString("id").orEmpty(),
                        posts = AppGraph.posts,
                        navController = navController,
                    )
                }
                composable(Routes.Account) {
                    AccountRoute(
                        auth = AppGraph.auth,
                        configured = AppGraph.firebaseEnabled,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .observeIdleTouches(session::onUserInteraction),
    ) {
        CompositionLocalProvider(LocalCloudPosts provides (posts as? CloudPosts), content = marketContent)
        SnackbarHost(
            marketSnackbar,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
                .padding(bottom = if (selectedTab != null) {
                    MarketStyle.barHeight + MarketStyle.tabContentBottomPadding
                } else 8.dp),
        )
    }
}
