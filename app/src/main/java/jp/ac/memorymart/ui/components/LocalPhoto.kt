package jp.ac.memorymart.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import jp.ac.memorymart.domain.model.MemoryPhoto

@Composable
internal fun LocalPhoto(
    photo: MemoryPhoto,
    modifier: Modifier = Modifier,
    fallback: @Composable () -> Unit,
) {
    val file = photo.localFile
    val context = LocalContext.current
    val request = remember(context, file) {
        ImageRequest.Builder(context).data(file)
            .diskCachePolicy(CachePolicy.DISABLED)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .build()
    }
    var loaded by remember(file) { mutableStateOf(false) }
    Box(modifier, contentAlignment = Alignment.Center) {
        if (!loaded) fallback()
        if (file != null) {
            AsyncImage(
                model = request,
                contentDescription = photo.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onSuccess = { loaded = true },
                onError = { loaded = false },
            )
        }
    }
}
