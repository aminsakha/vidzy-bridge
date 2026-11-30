package ir.kidzyland.story.feature.player.component

import android.media.AudioAttributes
import android.media.MediaPlayer
import ir.kidzyland.data.runtime.RuntimeConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

internal suspend fun playStoryTitle(titleHash: String, canPlay: () -> Boolean) {
    delay(500.milliseconds)
    if (!canPlay()) return

    val player = runCatching { MediaPlayer() }.getOrNull() ?: return
    try {
        suspendCancellableCoroutine { playback ->
            fun finish() {
                if (playback.isActive) playback.resume(Unit)
            }

            runCatching {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                player.setOnPreparedListener {
                    if (playback.isActive && canPlay()) {
                        runCatching { it.start() }.onFailure { finish() }
                    } else {
                        finish()
                    }
                }
                player.setOnCompletionListener { finish() }
                player.setOnErrorListener { _, _, _ ->
                    finish()
                    true
                }
                player.setDataSource(RuntimeConfig.env.fileBaseUrl + titleHash)
                player.prepareAsync()
            }.onFailure { finish() }
        }
    } finally {
        player.release()
    }
}
