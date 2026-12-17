package jp.ac.memorymart.ui.detail

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import jp.ac.memorymart.R
import jp.ac.memorymart.domain.model.MarketPost
import jp.ac.memorymart.ui.components.LocalCloudPosts
import jp.ac.memorymart.ui.components.MartButton
import kotlinx.coroutines.CancellationException

@Composable
internal fun RemoteAudioButton(post: MarketPost) {
    val repository = LocalCloudPosts.current ?: return
    val playback = remember(post.id, post.remote?.sessionRevision) { MemoryPlayback() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { playback.stop() }
    DisposableEffect(playback) { onDispose { playback.stop() } }

    val request = playback.request
    LaunchedEffect(playback, request) {
        if (request != null) {
            try {
                val url = repository.links(post).audioUrl
                if (playback.request === request) playback.prepare(checkNotNull(url))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                if (playback.request === request) playback.fail()
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MartButton(
            stringResource(if (request == null) R.string.api_audio_play else R.string.api_audio_stop),
            onClick = { if (request == null) playback.start() else playback.stop() },
        )
        if (playback.failed) {
            Text(stringResource(R.string.api_audio_failed), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

internal class MemoryPlayback {
    var request by mutableStateOf<Any?>(null)
        private set
    var failed by mutableStateOf(false)
        private set
    private var player: MediaPlayer? = null

    fun start() {
        failed = false
        request = Any()
    }

    fun prepare(url: String) {
        val media = MediaPlayer()
        player = media
        media.setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build(),
        )
        media.setOnPreparedListener {
            if (player === it) {
                try {
                    it.start()
                } catch (_: IllegalStateException) {
                    fail()
                }
            }
        }
        media.setOnCompletionListener { if (player === it) stop() }
        media.setOnErrorListener { source, _, _ ->
            if (player === source) fail()
            true
        }
        media.setDataSource(url)
        media.prepareAsync()
    }

    fun stop() {
        val previous = player
        player = null
        previous?.release()
        request = null
    }

    fun fail() {
        stop()
        failed = true
    }
}
