package jp.ac.memorymart.ui.navigation

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import jp.ac.memorymart.ui.market.post.PostFormStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MarketPost
import jp.ac.memorymart.data.repository.CommentRepository
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.domain.TimeAgoFormatter
import jp.ac.memorymart.domain.relatedMarketPosts
import jp.ac.memorymart.domain.toMemory
import jp.ac.memorymart.ui.detail.MemoryDetailScreen
import jp.ac.memorymart.ui.detail.MissingMemoryScreen
import jp.ac.memorymart.ui.market.MarketCommentExcerpt
import jp.ac.memorymart.ui.market.MarketCommentsScreen
import jp.ac.memorymart.ui.market.MarketDetailBar
import jp.ac.memorymart.ui.market.MarketDetailInfo
import jp.ac.memorymart.ui.market.MarketPageBar
import jp.ac.memorymart.ui.market.MarketSellerBlock
import jp.ac.memorymart.ui.market.MarketSellerScreen
import jp.ac.memorymart.ui.market.RelatedMarketRow
import jp.ac.memorymart.ui.market.rememberMarketTime
import jp.ac.memorymart.ui.shelf.chipRes
import jp.ac.memorymart.ui.shelf.titleRes
import jp.ac.memorymart.ui.soldout.SoldOutScreen

internal fun NavHostController.openMarketPost(post: MarketPost) {
    val route = if (post.isSoldOut) Routes.soldOut(post.id) else Routes.memory(post.id)
    navigate(route)
}

internal fun NavGraphBuilder.marketDetailDestinations(
    navController: NavHostController,
    posts: PostRepository,
    comments: CommentRepository,
    allowPosting: () -> Boolean,
) {
    val back: () -> Unit = { navController.popBackStack() }
    composable(
        route = Routes.Comments,
        arguments = listOf(
            navArgument("postId") { type = NavType.StringType },
            navArgument(Routes.CommentFocusArgument) {
                type = NavType.BoolType
                defaultValue = false
            },
        ),
    ) { entry ->
        val postId = entry.arguments?.getString("postId").orEmpty()
        val feed by posts.feed.collectAsStateWithLifecycle()
        val post = feed.posts.firstOrNull { it.id == postId }
        if (post == null || post.isSoldOut) {
            MissingMemoryScreen(onBack = back, backLabel = stringResource(R.string.auth_back))
        } else {
            val stream = remember(postId) { comments.observeComments(postId) }
            val items by stream.collectAsStateWithLifecycle(
                initialValue = posts.feed.value.commentsByPost[postId].orEmpty(),
            )
            val focus = entry.savedStateHandle.get<Boolean>(Routes.CommentFocusArgument) == true
            val draft: CommentDraftViewModel = viewModel(viewModelStoreOwner = entry)
            MarketCommentsScreen(
                comments = items,
                currentSellerId = feed.me.id,
                requestInputFocus = focus,
                onFocusConsumed = { entry.savedStateHandle[Routes.CommentFocusArgument] = false },
                onSend = { if (allowPosting()) comments.addComment(postId, it) else null },
                onDelete = comments::deleteComment,
                onBack = back,
                draft = draft.text,
                onDraftChange = { draft.text = it },
            )
        }
    }
    composable(
        route = Routes.Seller,
        arguments = listOf(navArgument("sellerId") { type = NavType.StringType }),
    ) { entry ->
        val sellerId = entry.arguments?.getString("sellerId").orEmpty()
        val feed by posts.feed.collectAsStateWithLifecycle()
        val seller = posts.getSeller(sellerId)
        if (seller == null) {
            MissingMemoryScreen(onBack = back, backLabel = stringResource(R.string.auth_back))
        } else {
            val sellerPosts = remember(feed.posts, sellerId) {
                feed.posts.filter { it.seller.id == sellerId }.sortedByDescending { it.postedAtMillis }
            }
            MarketSellerScreen(seller, sellerPosts, feed.likedIds, back, navController::openMarketPost, posts::toggleLike)
        }
    }
}

internal class CommentDraftViewModel : ViewModel() {
    var text by mutableStateOf("")
}

@Composable
internal fun MarketPostDetailRoute(
    id: String,
    posts: PostRepository,
    navController: NavHostController,
    backLabel: String,
    onTouchOfficial: (String) -> Unit,
    onDeletePost: () -> Unit,
) {
    val feed by posts.feed.collectAsStateWithLifecycle()
    val post = feed.posts.firstOrNull { it.id == id && !it.isSoldOut }
    val back: () -> Unit = { navController.popBackStack() }
    if (post == null) {
        MissingMemoryScreen(onBack = back, backLabel = backLabel)
        return
    }
    if (post.seller.isOfficial) {
        LaunchedEffect(id) { onTouchOfficial(id) }
    }
    val comments = feed.commentsByPost[id].orEmpty()
    val nowMillis = rememberMarketTime()
    val related = remember(post, feed.posts) { relatedMarketPosts(post, feed.posts) }
    val openSeller: () -> Unit = { navController.navigate(Routes.seller(post.seller.id)) }
    val openComments: () -> Unit = { navController.navigate(Routes.comments(id)) }
    val ask: () -> Unit = { navController.navigate(Routes.dialogue(id)) }
    MemoryDetailScreen(
        memory = post.toMemory(),
        marketPost = post,
        categoryLabel = stringResource(post.memory.category.titleRes()),
        onAsk = ask,
        onBack = back,
        topBar = { MarketPageBar(title = post.memory.title, onBack = back, backDescription = backLabel) },
        bottomBar = {
            MarketDetailBar(
                post, id in feed.likedIds, { posts.toggleLike(id) }, openComments, ask,
            )
        },
        belowTitle = {
            MarketDetailInfo(
                post,
                stringResource(post.memory.category.chipRes()),
                TimeAgoFormatter.format(post.postedAtMillis, nowMillis),
            )
        },
        afterIngredients = {
            MarketSellerBlock(post.seller, openSeller)
            MarketCommentExcerpt(comments, nowMillis, onSeeAll = openComments) {
                navController.navigate(Routes.comments(id, focusInput = true))
            }
            RelatedMarketRow(
                title = if (post.seller.isOfficial) {
                    stringResource(R.string.market_archive_other)
                } else {
                    stringResource(R.string.market_seller_other, post.seller.displayName)
                },
                posts = related.bySeller,
                likedIds = feed.likedIds,
                nowMillis = nowMillis,
                onOpen = navController::openMarketPost,
                onLike = posts::toggleLike,
                onSeeAll = openSeller,
            )
            RelatedMarketRow(
                title = stringResource(R.string.market_same_category),
                posts = related.byCategory,
                likedIds = feed.likedIds,
                nowMillis = nowMillis,
                onOpen = navController::openMarketPost,
                onLike = posts::toggleLike,
            )
            if (post.seller.isMe) DeleteMarketPostLink(id, onDeletePost)
        },
    )
}

@Composable
internal fun MarketSoldOutRoute(id: String, posts: PostRepository, navController: NavHostController) {
    val feed by posts.feed.collectAsStateWithLifecycle()
    val post = feed.posts.firstOrNull { it.id == id && it.isSoldOut }
    val back: () -> Unit = { navController.popBackStack() }
    if (post == null) {
        MissingMemoryScreen(onBack = back)
        return
    }
    val related = remember(post, feed.posts) { relatedMarketPosts(post, feed.posts).bySeller }
    SoldOutScreen(
        post = post,
        relatedPosts = related,
        likedIds = feed.likedIds,
        nowMillis = rememberMarketTime(),
        onBack = back,
        onOpenSeller = { navController.navigate(Routes.seller(post.seller.id)) },
        onOpenPost = navController::openMarketPost,
        onLike = posts::toggleLike,
    )
}

@Composable
private fun DeleteMarketPostLink(id: String, onDelete: () -> Unit) {
    var confirming by rememberSaveable(id) { mutableStateOf(false) }
    TextButton(
        onClick = { confirming = true },
        modifier = Modifier.heightIn(min = PostFormStyle.touch),
    ) {
        Text(stringResource(R.string.post_delete_link), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.post_delete_title)) },
            text = { Text(stringResource(R.string.post_delete_message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onDelete()
                }) { Text(stringResource(R.string.post_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.post_cancel)) }
            },
        )
    }
}
