package jp.ac.memorymart.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.domain.model.MemoryPhoto
import jp.ac.memorymart.ui.theme.MartDimens
import jp.ac.memorymart.ui.theme.MemoryMartTheme

/**
 * 写真が空なら何も出さない。1枚ならインジケーターなし。2枚以上は横に送る。
 * 見えていないページは合成しないので、画像も先にデコードしない。
 */
@Composable
fun PhotoGallery(
    photos: List<MemoryPhoto>,
    modifier: Modifier = Modifier,
) {
    PhotoPager(photos.size, modifier) { page ->
        MemoryPhotoPage(photo = photos[page])
    }
}

@Composable
internal fun MarketPostPhotoGallery(post: MarketPost, illustration: @Composable () -> Unit) {
    MarketPostImages(post, includeOtherPhotos = true) { photos, onError ->
        if (photos.isEmpty()) {
            illustration()
        } else {
            val shape = RoundedCornerShape(MartDimens.corner)
            val outline = MaterialTheme.colorScheme.outline
            PhotoPager(photos.size) { page ->
                val photo = photos[page]
                MarketPhoto(
                    photo = photo,
                    modifier = Modifier.fillMaxWidth().aspectRatio(PhotoAspectRatio)
                        .clip(shape).border(1.dp, outline, shape),
                    onError = { onError(photo) },
                ) {
                    if (page == 0) illustration() else PhotoPlaceholder(photo.caption)
                }
            }
        }
    }
}

private const val PhotoAspectRatio = 4f / 3f

@Composable
private fun PhotoPager(
    pageCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit,
) {
    if (pageCount == 0) return
    if (pageCount == 1) {
        Box(modifier.fillMaxWidth()) { content(0) }
        return
    }
    val pagerState = rememberPagerState(pageCount = { pageCount })
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PhotoAspectRatio),
        ) { page -> content(page) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(pageCount) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (active) 6.dp else 5.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun MemoryPhotoPage(
    photo: MemoryPhoto,
    modifier: Modifier = Modifier,
) {
    if (photo.localFile != null) {
        val shape = RoundedCornerShape(MartDimens.corner)
        LocalPhoto(
            photo = photo,
            modifier = modifier.fillMaxWidth().aspectRatio(PhotoAspectRatio)
                .clip(shape).border(1.dp, MaterialTheme.colorScheme.outline, shape),
        ) {
            PhotoPlaceholder(caption = photo.caption)
        }
        return
    }
    val context = LocalContext.current
    val resId = remember(photo.resName) {
        context.resources.getIdentifier(photo.resName, "drawable", context.packageName)
    }
    MemoryPhotoFrame(
        caption = photo.caption,
        resId = resId,
        modifier = modifier,
    )
}

@Composable
private fun MemoryPhotoFrame(
    caption: String,
    resId: Int,
    modifier: Modifier = Modifier,
) {
    if (resId == 0) {
        PhotoPlaceholder(caption = caption, modifier = modifier)
        return
    }
    val shape = RoundedCornerShape(MartDimens.corner)
    Image(
        painter = painterResource(resId),
        contentDescription = caption,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(PhotoAspectRatio)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape),
    )
}

@Preview(showBackground = true, widthDp = 360, name = "写真・未配置")
@Composable
private fun PhotoMissingPreview() {
    MemoryMartTheme {
        PhotoGallery(
            photos = listOf(
                MemoryPhoto("memory_photo_missing", "海沿いの道（写真）"),
                MemoryPhoto("memory_photo_missing_2", "砂浜に残った足あと（写真）"),
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360, name = "写真・画像あり")
@Composable
private fun PhotoPresentPreview() {
    MemoryMartTheme {
        PhotoGallery(
            photos = listOf(MemoryPhoto("ic_launcher_foreground", "海沿いの道（写真）")),
            modifier = Modifier.padding(16.dp),
        )
    }
}
