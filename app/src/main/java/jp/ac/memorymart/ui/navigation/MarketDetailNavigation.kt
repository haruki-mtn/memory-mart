package jp.ac.memorymart.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.data.repository.CommentRepository
import jp.ac.memorymart.data.repository.PostRepository
import jp.ac.memorymart.data.repository.PostLoadStatus
import jp.ac.memorymart.domain.format.TimeAgoFormatter
import jp.ac.memorymart.domain.relatedMarketPosts
import jp.ac.memorymart.domain.model.toMemory
import jp.ac.memorymart.ui.detail.MemoryDetailScreen
import jp.ac.memorymart.ui.detail.MissingMemoryScreen
import jp.ac.memorymart.ui.comments.MarketCommentExcerpt
import jp.ac.memorymart.ui.comments.MarketCommentsScreen
import jp.ac.memorymart.ui.detail.MarketDetailBar
import jp.ac.memorymart.ui.detail.MarketDetailInfo
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.detail.MarketSellerBlock
import jp.ac.memorymart.ui.home.PostReadMessage
import jp.ac.memorymart.ui.detail.RemotePostDetail
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import jp.ac.memorymart.ui.profile.MarketSellerScreen
import jp.ac.memorymart.ui.detail.RelatedMarketRow
import jp.ac.memorymart.ui.detail.rememberMarketTime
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
        if (post == null || post.isSoldOut || post.remote != null) {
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
                onSend = { comments.addComment(postId, it) },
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
                feed.posts.filter { it.remote == null && it.seller.id == sellerId }.sortedByDescending { it.postedAtMillis }
            }
            MarketSellerScreen(seller, sellerPosts, feed.likedIds, back, navController::openMarketPost, posts::toggleLike)
        }
    }
}

internal class CommentDraftViewModel : ViewModel() {
    var text by mutableStateOf("")
}

internal enum class PostDeletion { Idle, Deleting, Deleted, Failed }

internal class PostDeletionViewModel : ViewModel() {
    private val deletion = MutableStateFlow(PostDeletion.Idle)
    val state = deletion.asStateFlow()

    fun delete(posts: PostRepository, id: String) {
        if (deletion.value == PostDeletion.Deleting || deletion.value == PostDeletion.Deleted) return
        deletion.value = PostDeletion.Deleting
        viewModelScope.launch {
            try {
                deletion.value = if (posts.deletePost(id)) PostDeletion.Deleted else PostDeletion.Failed
            } finally {
                if (deletion.value == PostDeletion.Deleting) deletion.value = PostDeletion.Idle
            }
        }
    }
}

@Composable
internal fun MarketPostDetailRoute(
    id: String,
    posts: PostRepository,
    navController: NavHostController,
    backLabel: String,
    onTouchOfficial: (String) -> Unit,
    onDeleted: () -> Unit,
) {
    val feed by posts.feed.collectAsStateWithLifecycle()
    val deletion: PostDeletionViewModel = viewModel()
    val deleteState by deletion.state.collectAsStateWithLifecycle()
    LaunchedEffect(deleteState) {
        if (deleteState == PostDeletion.Deleted) onDeleted()
    }
    val post = (feed.posts.firstOrNull { it.id == id } ?: feed.searchedPosts[id])?.takeUnless { it.isSoldOut }
    val back: () -> Unit = { navController.popBackStack() }
    if (post == null) {
        if (feed.status == PostLoadStatus.Ready) MissingMemoryScreen(onBack = back, backLabel = backLabel)
        else MarketMissingDetail(feed.status, posts, back, backLabel)
        return
    }
    if (post.remote != null) {
        key(post.remote.sessionRevision) {
            val related = remember(post, feed.posts) { relatedMarketPosts(post, feed.posts).byCategory }
            val now = rememberMarketTime()
            RemotePostDetail(
                post, id in feed.likedIds, { posts.toggleLike(id) },
                { navController.navigate(Routes.dialogue(id)) }, back, backLabel,
                deleting = deleteState == PostDeletion.Deleting,
                deleteFailed = deleteState == PostDeletion.Failed,
                onDelete = { deletion.delete(posts, id) },
            ) {
                RelatedMarketRow(
                    title = stringResource(R.string.market_same_category),
                    posts = related,
                    likedIds = feed.likedIds,
                    nowMillis = now,
                    onOpen = navController::openMarketPost,
                    onLike = posts::toggleLike,
                )
            }
        }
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
        },
    )
}

@Composable
internal fun MarketMissingDetail(
    status: PostLoadStatus,
    posts: PostRepository,
    onBack: () -> Unit,
    backLabel: String,
) {
    val scope = rememberCoroutineScope()
    Scaffold(topBar = { MarketPageBar("", onBack, backDescription = backLabel) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            PostReadMessage(status, onRetry = { scope.launch { posts.refresh() } })
        }
    }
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
