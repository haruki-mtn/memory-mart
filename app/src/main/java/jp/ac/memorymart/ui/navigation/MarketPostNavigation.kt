package jp.ac.memorymart.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import jp.ac.memorymart.R
import jp.ac.memorymart.data.auth.AuthRepository
import jp.ac.memorymart.data.photo.PhotoStore
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.PostWriter
import jp.ac.memorymart.ui.listingreceipt.ListingReceiptScreen
import jp.ac.memorymart.ui.detail.MissingMemoryScreen
import jp.ac.memorymart.ui.market.post.PostDraftRoute
import jp.ac.memorymart.ui.market.post.PostDraftViewModel

private const val DRAFT_OWNER = "marketDraftOwner"

internal fun NavGraphBuilder.marketPostDestinations(
    navController: NavHostController,
    posts: PostRepository,
    photoStore: PhotoStore,
    auth: AuthRepository,
    onRequireLogin: () -> Unit,
) {
    composable(Routes.NewPost) { entry ->
        val user by auth.currentUser.collectAsStateWithLifecycle()
        val ownerId = user?.uid
        val originalOwner = entry.savedStateHandle.get<String>(DRAFT_OWNER)
        val writer = posts as? PostWriter
        if (ownerId == null || writer == null || (originalOwner != null && ownerId != originalOwner)) {
            LaunchedEffect(ownerId) {
                navController.popBackStack()
                if (ownerId == null) onRequireLogin()
            }
        } else {
            key(ownerId) {
                LaunchedEffect(entry) { entry.savedStateHandle[DRAFT_OWNER] = ownerId }
                val context = LocalContext.current.applicationContext
                val factory = remember(writer, ownerId, photoStore, context) {
                    viewModelFactory {
                        initializer { PostDraftViewModel(writer, ownerId, photoStore, context, createSavedStateHandle()) }
                    }
                }
                val model: PostDraftViewModel = viewModel(viewModelStoreOwner = entry, key = ownerId, factory = factory)
                PostDraftRoute(
                    model = model,
                    onClose = { navController.popBackStack() },
                    onPosted = { id ->
                        if (navController.currentBackStackEntry == entry) {
                            navController.getBackStackEntry(Routes.Home).savedStateHandle[RESET_MARKET_HOME] = true
                            navController.navigate(Routes.postComplete(id)) { popUpTo(Routes.Home) }
                        }
                    },
                )
            }
        }
    }
    composable(
        route = Routes.PostComplete,
        arguments = listOf(navArgument("postId") { type = NavType.StringType }),
        enterTransition = { EnterTransition.None },
    ) { entry ->
        val feed by posts.feed.collectAsStateWithLifecycle()
        val id = entry.arguments?.getString("postId").orEmpty()
        val post = feed.posts.firstOrNull { it.id == id && it.remote?.isMine == true }
        val home: () -> Unit = {
            navController.getBackStackEntry(Routes.Home).savedStateHandle[RESET_MARKET_HOME] = true
            navController.popBackStack(Routes.Home, inclusive = false)
        }
        if (post == null && feed.status != PostLoadStatus.Ready) {
            MarketMissingDetail(feed.status, posts, home, stringResource(R.string.post_back_home))
        } else if (post == null) {
            MissingMemoryScreen(home, backLabel = stringResource(R.string.post_back_home))
        } else {
            ListingReceiptScreen(
                post = post.copy(seller = feed.me),
                onHome = home,
                onViewMemory = {
                    navController.navigate(Routes.memory(post.id)) {
                        popUpTo(Routes.Home)
                    }
                },
                onContinue = {
                    navController.navigate(Routes.NewPost) { popUpTo(Routes.Home) }
                },
            )
        }
    }
}
