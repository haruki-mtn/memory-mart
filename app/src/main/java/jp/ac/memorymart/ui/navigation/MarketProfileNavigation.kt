package jp.ac.memorymart.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import jp.ac.memorymart.R
import jp.ac.memorymart.data.repository.NotificationRepository
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.ui.detail.MissingMemoryScreen
import jp.ac.memorymart.ui.about.MarketAboutScreen
import jp.ac.memorymart.ui.profile.MarketCollectionScreen
import jp.ac.memorymart.ui.notice.MarketNoticeDetailScreen

internal fun NavGraphBuilder.marketProfileDestinations(
    navController: NavHostController,
    posts: PostRepository,
    notifications: NotificationRepository,
    onNewPost: () -> Unit,
) {
    val back: () -> Unit = { navController.popBackStack() }
    listOf(Routes.MyPosts, Routes.LikedPosts).forEach { route ->
        composable(route) {
            val feed by posts.feed.collectAsStateWithLifecycle()
            val own = route == Routes.MyPosts
            val items = remember(feed.posts, feed.searchedPosts, feed.likedIds, own) {
                if (own) feed.posts.filter { it.remote?.isMine == true }
                else (feed.posts + feed.searchedPosts.values).distinctBy { it.id }.filter { it.id in feed.likedIds }
            }
            MarketCollectionScreen(
                title = stringResource(if (own) R.string.market_profile_posts else R.string.market_profile_likes),
                emptyMessage = stringResource(if (own) R.string.market_profile_posts_empty else R.string.market_profile_likes_empty),
                posts = items,
                likedIds = feed.likedIds,
                onBack = back,
                onOpen = navController::openMarketPost,
                onLike = posts::toggleLike,
                onNewPost = onNewPost.takeIf { own },
            )
        }
    }
    composable(Routes.About) { MarketAboutScreen(back) }
    composable(Routes.NoticeDetail, arguments = listOf(navArgument("noticeId") { type = NavType.StringType })) { entry ->
        val notice = notifications.getOfficial(entry.arguments?.getString("noticeId").orEmpty())
        if (notice == null) {
            MissingMemoryScreen(onBack = back, backLabel = stringResource(R.string.auth_back))
        } else {
            MarketNoticeDetailScreen(notice, back)
        }
    }
}
