package jp.ac.memorymart.ui.market.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryCategory
import jp.ac.memorymart.data.model.MemoryPhoto
import jp.ac.memorymart.domain.MAX_POST_PHOTOS
import jp.ac.memorymart.domain.PostDraft
import jp.ac.memorymart.domain.PostPhotoTarget
import jp.ac.memorymart.ui.components.LocalPhoto
import jp.ac.memorymart.ui.components.dashedRoundBorder
import jp.ac.memorymart.ui.components.illustration.IllustrationState
import jp.ac.memorymart.ui.components.illustration.PackageIllustration
import jp.ac.memorymart.ui.market.MarketGlyph
import jp.ac.memorymart.ui.market.MarketIcon
import jp.ac.memorymart.ui.market.MarketStyle
import jp.ac.memorymart.ui.theme.MemoryMartTheme

private object PostPhotoStyle {
    val thumbnailSize = 160.dp
    val illustrationSize = 104.dp
    const val illustrationAlpha = 0.5f
    val blockGap = 24.dp
    val explanationGap = 16.dp
    val tileGap = 8.dp
    val tileCorner = 8.dp
    val removeSize = 24.dp
}

@Composable
internal fun PostPhotos(
    draft: PostDraft,
    onOpen: (PostPhotoTarget) -> Unit,
    onRemoveThumbnail: () -> Unit,
    onRemovePhoto: (MemoryPhoto) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PostPhotoStyle.blockGap)) {
        Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
            PhotoHeading(R.string.post_photo_main, R.string.post_thumbnail_label)
            Row(horizontalArrangement = Arrangement.spacedBy(PostPhotoStyle.explanationGap)) {
                ThumbnailField(draft, { onOpen(PostPhotoTarget.THUMBNAIL) }, onRemoveThumbnail)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
                    Text(stringResource(R.string.post_thumbnail_help), fontSize = 12.sp)
                    if (draft.thumbnail == null) {
                        val note = if (draft.category == null) R.string.post_thumbnail_choose_shelf
                        else R.string.post_thumbnail_art_preview
                        PhotoNote(note)
                    }
                }
            }
        }
        HorizontalDivider()
        Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PhotoHeading(R.string.post_photos, R.string.post_photos_label)
                Text(
                    stringResource(R.string.post_counter, draft.photos.size, MAX_POST_PHOTOS),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(stringResource(R.string.post_other_photos_help, MAX_POST_PHOTOS), fontSize = 12.sp)
            OtherPhotoTiles(draft, { onOpen(PostPhotoTarget.OTHER_PHOTOS) }, onRemovePhoto)
            if (draft.showThumbnailNotice) PhotoNote(R.string.post_thumbnail_list_notice)
        }
        if (draft.processing) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                PhotoNote(R.string.post_processing)
            }
        }
    }
}

@Composable
private fun PhotoHeading(title: Int, label: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(title), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(stringResource(label), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PhotoNote(label: Int) {
    Text(stringResource(label), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ThumbnailField(draft: PostDraft, onOpen: () -> Unit, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val corner = MarketStyle.artCorner
    val photo = draft.thumbnail
    val description = stringResource(
        if (photo == null) R.string.post_thumbnail_add else R.string.post_thumbnail_change,
    )
    val frame = Modifier.size(PostPhotoStyle.thumbnailSize).clip(RoundedCornerShape(corner))
        .background(colors.surfaceVariant)
        .clickable(enabled = !draft.processing, role = Role.Button, onClick = onOpen)
        .semantics { contentDescription = description }
    if (photo == null) {
        Column(
            modifier = frame.dashedRoundBorder(colors.onSurfaceVariant, corner, dash = 4.dp, gap = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            val category = draft.category
            if (category != null) {
                Box(Modifier.clearAndSetSemantics {}) {
                    PackageIllustration(
                        category = category,
                        motif = draft.motif,
                        state = IllustrationState.STOCKED,
                        modifier = Modifier.size(PostPhotoStyle.illustrationSize)
                            .alpha(PostPhotoStyle.illustrationAlpha),
                    )
                }
            } else {
                MarketGlyph(MarketIcon.CAMERA, colors.onSurfaceVariant)
            }
            Text(stringResource(R.string.post_thumbnail_add_label), style = MaterialTheme.typography.labelSmall)
        }
    } else {
        Box(frame) {
            DraftPhoto(photo, Modifier.matchParentSize())
            Text(
                stringResource(R.string.post_photo_main),
                Modifier.align(Alignment.TopStart).padding(6.dp)
                    .background(colors.surface, CircleShape).padding(horizontal = 6.dp, vertical = 2.dp),
                fontSize = 10.sp,
            )
            RemovePhotoButton(
                stringResource(R.string.post_thumbnail_remove),
                Modifier.align(Alignment.TopEnd),
                onRemove,
            )
        }
    }
}

@Composable
private fun OtherPhotoTiles(draft: PostDraft, onAdd: () -> Unit, onRemove: (MemoryPhoto) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val corner = PostPhotoStyle.tileCorner
    val shape = RoundedCornerShape(corner)
    val gap = PostPhotoStyle.tileGap
    val maxWidth = PostFormStyle.photoSize * MAX_POST_PHOTOS + gap * (MAX_POST_PHOTOS - 1)
    Row(Modifier.widthIn(max = maxWidth).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
        repeat(MAX_POST_PHOTOS) { index ->
            val photo = draft.photos.getOrNull(index)
            val frame = Modifier.weight(1f).aspectRatio(1f).clip(shape)
            if (photo != null) {
                Box(frame.background(colors.surfaceVariant)) {
                    DraftPhoto(photo, Modifier.matchParentSize())
                    RemovePhotoButton(
                        stringResource(R.string.post_photo_remove, index + 1),
                        Modifier.align(Alignment.TopEnd),
                    ) { onRemove(photo) }
                }
            } else {
                val next = index == draft.photos.size
                val color = if (next) colors.onSurfaceVariant else colors.outline
                val outline = frame.dashedRoundBorder(color, corner, dash = 4.dp, gap = 3.dp)
                val action = if (next) {
                    val label = stringResource(R.string.post_other_photo_add, draft.remainingPhotos)
                    Modifier.clickable(enabled = !draft.processing, role = Role.Button, onClick = onAdd)
                        .semantics { contentDescription = label }
                } else Modifier
                Box(outline.then(action), contentAlignment = Alignment.Center) {
                    if (next) MarketGlyph(MarketIcon.ADD, colors.onSurfaceVariant, size = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun DraftPhoto(photo: MemoryPhoto, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    if (LocalInspectionMode.current) {
        Box(modifier.background(colors.secondary.copy(alpha = MarketStyle.artTint)))
    } else {
        LocalPhoto(photo, modifier) {
            Text(photo.caption, Modifier.padding(8.dp), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun RemovePhotoButton(description: String, modifier: Modifier, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onRemove,
        modifier = modifier.size(PostFormStyle.touch).semantics { contentDescription = description },
    ) {
        Box(
            Modifier.size(PostPhotoStyle.removeSize).background(colors.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MarketGlyph(MarketIcon.CLOSE, colors.onSurface, size = 15.dp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PhotoSourceSheet(onDismiss: () -> Unit, onCamera: () -> Unit, onLibrary: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        PhotoSourceOptions(onCamera, onLibrary, onDismiss)
    }
}

@Composable
private fun PhotoSourceOptions(onCamera: () -> Unit, onLibrary: () -> Unit, onCancel: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = PostFormStyle.edge).padding(bottom = 12.dp)) {
        Text(
            stringResource(R.string.post_photo_add),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        PhotoSourceOption(R.string.post_camera, onCamera)
        PhotoSourceOption(R.string.post_library, onLibrary)
        PhotoSourceOption(R.string.post_cancel, onCancel)
    }
}

@Composable
private fun PhotoSourceOption(label: Int, onClick: () -> Unit) {
    val description = stringResource(label)
    Box(
        Modifier.fillMaxWidth().heightIn(min = PostFormStyle.touch).clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }.padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) { Text(description) }
}

@Composable
private fun PostPhotosPreview(thumbnail: Boolean, count: Int) {
    val caption = stringResource(R.string.post_photo_caption)
    val draft = PostDraft().selectCategory(MemoryCategory.DRINK).copy(
        thumbnail = if (thumbnail) MemoryPhoto("", caption) else null,
        photos = List(count) { MemoryPhoto("", caption) },
    )
    MemoryMartTheme {
        Box(Modifier.padding(PostFormStyle.edge)) { PostPhotos(draft, {}, {}, {}) }
    }
}

@Preview(showBackground = true, widthDp = 360, name = "棚選択済み・写真なし")
@Composable
private fun PhotosEmptyPreview() = PostPhotosPreview(thumbnail = false, count = 0)

@Preview(showBackground = true, widthDp = 360, name = "サムネイルのみ")
@Composable
private fun ThumbnailOnlyPreview() = PostPhotosPreview(thumbnail = true, count = 0)

@Preview(showBackground = true, widthDp = 360, name = "サムネイルとほかの写真2枚")
@Composable
private fun ThumbnailAndOtherPhotosPreview() = PostPhotosPreview(thumbnail = true, count = 2)

@Preview(showBackground = true, widthDp = 360, name = "ほかの写真のみ")
@Composable
private fun OtherPhotosOnlyPreview() = PostPhotosPreview(thumbnail = false, count = 2)

@Preview(showBackground = true, widthDp = 360, name = "ほかの写真3枚")
@Composable
private fun PhotosFullPreview() = PostPhotosPreview(thumbnail = true, count = MAX_POST_PHOTOS)

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PhotoSourceSheetPreview() {
    MemoryMartTheme { PhotoSourceOptions({}, {}, {}) }
}
