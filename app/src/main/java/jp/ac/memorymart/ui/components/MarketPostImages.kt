package jp.ac.memorymart.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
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
import jp.ac.memorymart.data.model.MarketPost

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
internal fun MarketPhoto(
    photo: ResolvedMarketPhoto,
    modifier: Modifier,
    onError: () -> Unit,
    loading: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val request = remember(context, photo.model) {
        ImageRequest.Builder(context).data(photo.model).apply {
            if (photo.model is File) {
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
