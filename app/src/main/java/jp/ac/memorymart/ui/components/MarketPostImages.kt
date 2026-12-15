package jp.ac.memorymart.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import java.io.File
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.data.api.MemoryLinks
import jp.ac.memorymart.data.repository.CloudPosts
import jp.ac.memorymart.data.repository.PostReadException

internal val LocalCloudPosts = staticCompositionLocalOf<CloudPosts?> { null }

internal data class ResolvedMarketPhoto(val model: Any, val caption: String)

/**
 * The card and gallery start with the same thumbnail. Failed candidates are removed so the
 * next thumbnail or gallery photo can take their place, with the illustration if none remain.
 */
@Composable
internal fun MarketPostImages(
    post: MarketPost,
    includeOtherPhotos: Boolean,
    content: @Composable (List<ResolvedMarketPhoto>, (ResolvedMarketPhoto) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val caption = stringResource(R.string.market_card_image, post.memory.title)
    if (post.remote != null) {
        RemotePostImages(post, caption, content)
        return
    }
    val otherPhotos = if (includeOtherPhotos) post.memory.photos else emptyList()
    val thumbnails = remember(context, post.isSoldOut, post.coverImageName, post.thumbnail, caption) {
        if (post.isSoldOut) emptyList() else buildList {
            listOfNotNull(post.coverImageName, post.thumbnail?.resName)
                .filter { it.isNotBlank() }.distinct().forEach { name ->
                    val id = context.resources.getIdentifier(name, "drawable", context.packageName)
                    if (id != 0) add(ResolvedMarketPhoto(id, caption))
                }
            post.thumbnail?.localFile?.takeIf { it.isFile }?.let {
                add(ResolvedMarketPhoto(it, caption))
            }
        }
    }
    val photos = remember(context, post.isSoldOut, otherPhotos) {
        if (post.isSoldOut) emptyList() else otherPhotos.mapNotNull { photo ->
            val file = photo.localFile
            val model = if (file != null) {
                file.takeIf { it.isFile }
            } else {
                context.resources.getIdentifier(photo.resName, "drawable", context.packageName)
                    .takeIf { it != 0 }
            }
            model?.let { ResolvedMarketPhoto(it, photo.caption) }
        }
    }
    var failed by remember(post.id, thumbnails, photos) { mutableStateOf(emptySet<ResolvedMarketPhoto>()) }
    val thumbnail = thumbnails.firstOrNull { it !in failed }
    content(listOfNotNull(thumbnail) + photos.filterNot { it in failed }) { failed = failed + it }
}

@Composable
private fun RemotePostImages(
    post: MarketPost,
    caption: String,
    content: @Composable (List<ResolvedMarketPhoto>, (ResolvedMarketPhoto) -> Unit) -> Unit,
) {
    val repository = LocalCloudPosts.current
    val remote = post.remote
    if (repository == null || remote?.hasPhoto != true) {
        content(emptyList()) {}
        return
    }
    key(post.id, remote.sessionRevision) {
        var links by remember { mutableStateOf<MemoryLinks?>(null) }
        var failedLinks by remember { mutableStateOf<MemoryLinks?>(null) }
        LaunchedEffect(repository, failedLinks) {
            try {
                links = repository.links(post, previous = failedLinks)
            } catch (_: PostReadException) {
                links = null
            }
        }
        val current = links
        val photos = current?.media.orEmpty().filter { it.mediaType == "photo" }
            .map { ResolvedMarketPhoto(it.downloadUrl, caption) }
            .ifEmpty { listOfNotNull(current?.photoUrl?.let { ResolvedMarketPhoto(it, caption) }) }
        key(failedLinks != null) {
            content(photos) {
                links = null
                if (failedLinks == null) failedLinks = current
            }
        }
    }
}

@Composable
internal fun MarketPhoto(
    photo: ResolvedMarketPhoto,
    modifier: Modifier,
    onError: () -> Unit,
    loading: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val request = remember(context, photo.model) {
        ImageRequest.Builder(context).data(photo.model).apply {
            if (photo.model is File || photo.model is String) {
                diskCachePolicy(CachePolicy.DISABLED)
                memoryCachePolicy(CachePolicy.DISABLED)
            }
        }.build()
    }
    key(request) {
        var loaded by remember { mutableStateOf(false) }
        Box(modifier, contentAlignment = Alignment.Center) {
            if (!loaded) loading()
            AsyncImage(
                model = request,
                contentDescription = photo.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onSuccess = { loaded = true },
                onError = {
                    loaded = false
                    onError()
                },
            )
        }
    }
}
