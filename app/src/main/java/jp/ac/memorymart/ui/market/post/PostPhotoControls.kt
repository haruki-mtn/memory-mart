package jp.ac.memorymart.ui.market.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import jp.ac.memorymart.R
import jp.ac.memorymart.data.model.MemoryPhoto
import jp.ac.memorymart.ui.components.LocalPhoto
import jp.ac.memorymart.ui.components.dashedRoundBorder
import jp.ac.memorymart.ui.market.MarketGlyph
import jp.ac.memorymart.ui.market.MarketIcon
import jp.ac.memorymart.ui.market.MarketStyle
import jp.ac.memorymart.ui.theme.MemoryMartTheme

private object PostPhotoStyle {
    val thumbnailSize = 160.dp
    val explanationGap = 16.dp
    val removeSize = 24.dp
}

@Composable
internal fun PostPhoto(
    photo: MemoryPhoto?,
    processing: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap)) {
        DraftHeading(stringResource(R.string.post_photo_main), required = true)
        Row(horizontalArrangement = Arrangement.spacedBy(PostPhotoStyle.explanationGap)) {
            ThumbnailField(photo, enabled && !processing, onOpen, onRemove)
            Text(stringResource(R.string.post_photo_required_help), fontSize = 12.sp)
        }
        if (processing) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PostFormStyle.itemGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                Text(stringResource(R.string.post_processing), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ThumbnailField(photo: MemoryPhoto?, enabled: Boolean, onOpen: () -> Unit, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val corner = MarketStyle.artCorner
    val description = stringResource(
        if (photo == null) R.string.post_thumbnail_add else R.string.post_thumbnail_change,
    )
    val frame = Modifier.size(PostPhotoStyle.thumbnailSize).clip(RoundedCornerShape(corner))
        .background(colors.surfaceVariant)
        .clickable(enabled = enabled, role = Role.Button, onClick = onOpen)
        .semantics { contentDescription = description }
    if (photo == null) {
        Column(
            modifier = frame.dashedRoundBorder(colors.onSurfaceVariant, corner, dash = 4.dp, gap = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            MarketGlyph(MarketIcon.CAMERA, colors.onSurfaceVariant)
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
                enabled,
                onRemove,
            )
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
private fun RemovePhotoButton(description: String, modifier: Modifier, enabled: Boolean, onRemove: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    IconButton(
        onClick = onRemove,
        enabled = enabled,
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

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PhotoSourceSheetPreview() {
    MemoryMartTheme { PhotoSourceOptions({}, {}, {}) }
}
