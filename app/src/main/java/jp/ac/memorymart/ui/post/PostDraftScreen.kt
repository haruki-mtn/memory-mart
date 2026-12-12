package jp.ac.memorymart.ui.post

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MemoryCategory
import jp.ac.memorymart.domain.post.PostField
import jp.ac.memorymart.domain.post.PostCategoryChoice
import jp.ac.memorymart.domain.post.PostDraftValidator
import jp.ac.memorymart.domain.post.PostVisibility
import jp.ac.memorymart.ui.detail.MarketPageBar
import jp.ac.memorymart.ui.detail.MemoryPlayback
import jp.ac.memorymart.ui.shelf.titleRes
import jp.ac.memorymart.ui.theme.MemoryMartTheme

@Composable
internal fun PostDraftRoute(
    model: PostDraftViewModel,
    onClose: () -> Unit,
    onPosted: (String) -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val focus = LocalFocusManager.current
    val caption = stringResource(R.string.post_photo_caption)
    val playback = remember(model) { MemoryPlayback() }
    var photoSheet by rememberSaveable { mutableStateOf(false) }
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val capture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) {
        model.onCaptureResult(it, caption)
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        model.onPickerResult(it, caption)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) model.denyMicrophone()
        else if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) model.startRecording()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        playback.stop()
        model.onStop()
    }
    DisposableEffect(model, playback) {
        onDispose {
            playback.stop()
            model.onStop()
        }
    }

    LaunchedEffect(model, context) {
        model.messages.collect { snackbar.showSnackbar(context.getString(it)) }
    }
    LaunchedEffect(state.postedId) {
        state.postedId?.let(onPosted)
    }
    val close: () -> Unit = {
        if (state.editable) {
            if (state.draft.hasInput || state.processingPhoto || state.elapsedSeconds != null) {
                playback.stop()
                model.stopRecording()
                confirmDiscard = true
            } else onClose()
        }
    }
    BackHandler(onBack = close)
    PostDraftScreen(
        state = state,
        snackbar = snackbar,
        playing = playback.request != null,
        playbackFailed = playback.failed,
        onClose = close,
        onOpenPhotos = { photoSheet = true },
        onRemovePhoto = model::removePhoto,
        onCategory = model::selectCategory,
        onRetryCategories = model::reloadCategories,
        onEdit = model::edit,
        onYear = model::editYear,
        onVisibility = model::setVisibility,
        onRecord = {
            playback.stop()
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                model.startRecording()
            } else permission.launch(Manifest.permission.RECORD_AUDIO)
        },
        onStopRecording = model::stopRecording,
        onPlay = {
            if (playback.request != null) playback.stop()
            else state.draft.audio?.let { file ->
                playback.start()
                try {
                    playback.prepare(file.absolutePath)
                } catch (_: Exception) {
                    playback.fail()
                }
            }
        },
        onSettings = {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }
        },
        onSubmit = {
            playback.stop()
            focus.clearFocus()
            model.submit()
        },
    )

    if (photoSheet && state.editable) {
        PhotoSourceSheet(
            onDismiss = { photoSheet = false },
            onCamera = {
                photoSheet = false
                model.startCapture { capture.launch(it) }
            },
            onLibrary = {
                photoSheet = false
                model.startPicker {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            },
        )
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            containerColor = MaterialTheme.colorScheme.surface,
            text = { Text(stringResource(R.string.post_discard_message)) },
            confirmButton = {
                FormAction(R.string.post_discard) {
                    confirmDiscard = false
                    model.discard()
                    onClose()
                }
            },
            dismissButton = { FormAction(R.string.post_continue) { confirmDiscard = false } },
        )
    }
}

@Composable
private fun PostDraftScreen(
    state: PostFormState,
    snackbar: SnackbarHostState,
    playing: Boolean = false,
    playbackFailed: Boolean = false,
    onClose: () -> Unit,
    onOpenPhotos: () -> Unit,
    onRemovePhoto: () -> Unit,
    onCategory: (PostCategoryChoice) -> Unit,
    onRetryCategories: () -> Unit,
    onEdit: (PostField, String) -> Unit,
    onYear: (String) -> Unit,
    onVisibility: (PostVisibility) -> Unit,
    onRecord: () -> Unit,
    onStopRecording: () -> Unit,
    onPlay: () -> Unit,
    onSettings: () -> Unit,
    onSubmit: () -> Unit,
) {
    val draft = state.draft
    val colors = MaterialTheme.colorScheme
    Scaffold(
        containerColor = colors.surface,
        topBar = {
            MarketPageBar(stringResource(R.string.post_submit), onClose, centered = true, backEnabled = state.editable)
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Surface(color = colors.surface, modifier = Modifier.navigationBarsPadding().imePadding()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = PostFormStyle.edge, vertical = 8.dp)) {
                    if (state.sendFailed) FormNote(R.string.post_send_failed)
                    val action = stringResource(if (state.sending) R.string.post_sending else R.string.post_submit)
                    Button(
                        onClick = onSubmit,
                        enabled = state.canSubmit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.onSecondary,
                        ),
                        modifier = Modifier.fillMaxWidth().heightIn(min = PostFormStyle.touch)
                            .semantics { contentDescription = action },
                    ) { Text(action) }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = PostFormStyle.edge, vertical = PostFormStyle.gap),
            verticalArrangement = Arrangement.spacedBy(PostFormStyle.gap),
        ) {
            PostPhoto(draft.photo, state.processingPhoto, state.editable, onOpenPhotos, onRemovePhoto)
            HorizontalDivider()
            RecordingField(state, playing, playbackFailed, onRecord, onStopRecording, onPlay, onSettings)
            HorizontalDivider()
            CategoryField(state, onCategory, onRetryCategories)
            PostField.entries.forEach { field ->
                DraftTextField(field, draft.fields[field].orEmpty(), onEdit,
                    required = field != PostField.FEELING, enabled = state.editable)
            }
            val yearLabel = stringResource(R.string.post_recorded_year)
            val yearInvalid = !PostDraftValidator.validYear(draft.year)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DraftHeading(yearLabel)
                TextField(
                    value = draft.year,
                    onValueChange = onYear,
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = yearLabel },
                    enabled = state.editable,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (yearInvalid) {
                        { Text(stringResource(R.string.post_year_invalid, PostDraftValidator.FIRST_YEAR, PostDraftValidator.currentYear),
                            color = colors.onSurfaceVariant) }
                    } else null,
                )
            }
            VisibilityField(draft.visibility, state.editable, onVisibility)
            HorizontalDivider()
            PriceRow()
        }
    }
}

@Composable
private fun CategoryField(state: PostFormState, onCategory: (PostCategoryChoice) -> Unit, onRetry: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        DraftHeading(stringResource(R.string.post_shelf), required = true)
        when {
            state.loadingCategories -> FormNote(R.string.post_loading_categories)
            state.categories.isEmpty() -> {
                FormNote(R.string.post_categories_failed)
                FormAction(R.string.api_posts_retry, state.editable, onRetry)
            }
            else -> Box {
                val selected = state.draft.category
                TextButton(
                    onClick = { expanded = true },
                    enabled = state.editable,
                    modifier = Modifier.heightIn(min = PostFormStyle.touch),
                ) {
                    Text(if (selected == null) stringResource(R.string.post_missing_shelf) else categoryLabel(selected))
                }
                DropdownMenu(
                    expanded = expanded && state.editable,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.heightIn(max = 320.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    state.categories.forEach { choice ->
                        DropdownMenuItem(
                            text = { Text(categoryLabel(choice)) },
                            onClick = {
                                expanded = false
                                onCategory(choice)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun categoryLabel(choice: PostCategoryChoice): String =
    choice.shelf?.let { stringResource(it.titleRes()) } ?: choice.name

@Composable
private fun RecordingField(
    state: PostFormState,
    playing: Boolean,
    playbackFailed: Boolean,
    onRecord: () -> Unit,
    onStop: () -> Unit,
    onPlay: () -> Unit,
    onSettings: () -> Unit,
) {
    Column {
        DraftHeading(stringResource(R.string.post_audio), required = true)
        val elapsed = state.elapsedSeconds
        when {
            elapsed != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                FormAction(R.string.post_record_stop, state.editable, onStop)
                Text(stringResource(R.string.post_record_elapsed, elapsed))
            }
            state.draft.audio == null -> FormAction(R.string.post_record, state.editable, onRecord)
            else -> Row {
                FormAction(if (playing) R.string.api_audio_stop else R.string.post_record_listen, state.editable, onPlay)
                FormAction(R.string.post_record_again, state.editable, onRecord)
            }
        }
        if (playbackFailed && state.draft.audio != null) FormNote(R.string.api_audio_failed)
        if (state.microphoneDenied) {
            FormNote(R.string.post_mic_denied)
            FormAction(R.string.post_mic_settings, state.editable, onSettings)
        }
    }
}

@Composable
private fun VisibilityField(selected: PostVisibility, enabled: Boolean, onSelect: (PostVisibility) -> Unit) {
    Column(Modifier.selectableGroup()) {
        DraftHeading(stringResource(R.string.post_visibility))
        PostVisibility.entries.forEach { option ->
            val isSelected = selected == option
            val isPublic = option == PostVisibility.PUBLIC
            Row(
                Modifier.fillMaxWidth().heightIn(min = PostFormStyle.touch)
                    .selectable(isSelected, enabled = enabled, role = Role.RadioButton, onClick = { onSelect(option) }),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(isSelected, onClick = null, enabled = enabled)
                Text(stringResource(if (isPublic) R.string.post_public else R.string.post_private))
            }
            if (isPublic) FormNote(R.string.post_public_help)
        }
    }
}

@Composable
private fun FormNote(res: Int) {
    Text(stringResource(res), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun FormAction(res: Int, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick, enabled = enabled, modifier = Modifier.heightIn(min = PostFormStyle.touch)) {
        Text(stringResource(res))
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PostDraftPreview() {
    MemoryMartTheme {
        PostDraftScreen(
            state = PostFormState(loadingCategories = false, categories = listOf(PostCategoryChoice("drink", "", MemoryCategory.DRINK))),
            snackbar = remember { SnackbarHostState() },
            onClose = {}, onOpenPhotos = {}, onRemovePhoto = {}, onCategory = {}, onRetryCategories = {},
            onEdit = { _, _ -> }, onYear = {}, onVisibility = {}, onRecord = {}, onStopRecording = {}, onPlay = {},
            onSettings = {}, onSubmit = {},
        )
    }
}
