package jp.ac.memorymart.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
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
import jp.ac.memorymart.data.photo.PhotoStore
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.ui.listingreceipt.ListingReceiptScreen
import jp.ac.memorymart.ui.detail.MissingMemoryScreen
import jp.ac.memorymart.ui.market.post.PostDraftRoute
import jp.ac.memorymart.ui.market.post.PostDraftViewModel

internal fun NavGraphBuilder.marketPostDestinations(
    navController: NavHostController,
    posts: PostRepository,
    photoStore: PhotoStore,
) {
    composable(Routes.NewPost) { entry ->
        val factory = remember(posts, photoStore) {
            viewModelFactory { initializer { PostDraftViewModel(posts, photoStore, createSavedStateHandle()) } }
        }
        val model: PostDraftViewModel = viewModel(viewModelStoreOwner = entry, factory = factory)
        PostDraftRoute(
            model = model,
            onClose = { navController.popBackStack() },
            onPosted = { post ->
                navController.getBackStackEntry(Routes.Home).savedStateHandle[RESET_MARKET_HOME] = true
                navController.navigate(Routes.postComplete(post.id)) { popUpTo(Routes.Home) }
            },
        )
    }
    composable(
        route = Routes.PostComplete,
        arguments = listOf(navArgument("postId") { type = NavType.StringType }),
        enterTransition = { EnterTransition.None },
    ) { entry ->
        val post = posts.getPost(entry.arguments?.getString("postId").orEmpty())
        val home: () -> Unit = {
            navController.getBackStackEntry(Routes.Home).savedStateHandle[RESET_MARKET_HOME] = true
            navController.popBackStack(Routes.Home, inclusive = false)
        }
        if (post == null) {
            MissingMemoryScreen(home, backLabel = stringResource(R.string.post_back_home))
        } else {
            ListingReceiptScreen(
                post = post,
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
