package ir.kidzyland.story.feature.challenge.questions

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.story.di.ApplicationScope
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.questions.model.AudioRecording
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class ChallengeAudioSession @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferences: StoryPreferences,
    @ApplicationScope private val applicationScope: CoroutineScope,
) {
    private lateinit var scope: CoroutineScope
    private lateinit var readAudio: (Long) -> AudioRecording?
    private lateinit var setAudio: (Long, AudioRecording) -> Unit
    private lateinit var onRecorded: (Long) -> Unit
    private lateinit var audioError: (Int) -> Unit
    private var waveformSamplePeriodMs = 100L
    private var nextWaveformSampleMs = 100L
    private var audioJob: Job? = null
    private var activeAudioId: Long? = null
    private var previousTake: AudioRecording? = null
    private var stopAfterStart = false
    private var startingRecording = false
    var isScreenActive: Boolean = true
        private set

    fun initialize(
        scope: CoroutineScope,
        readAudio: (Long) -> AudioRecording?,
        setAudio: (Long, AudioRecording) -> Unit,
        onRecorded: (Long) -> Unit,
        onError: (Int) -> Unit,
    ) {
        this.scope = scope
        this.readAudio = readAudio
        this.setAudio = setAudio
        this.onRecorded = onRecorded
        this.audioError = onError
        onInterrupted = { scope.launch { interrupt() } }
    }

    fun setScreenActive(active: Boolean) {
        isScreenActive = active
        if (!active) interrupt()
    }

    fun startRecording(questionId: Long) {
        val current = readAudio(questionId) ?: AudioRecording()
        interrupt()
        if (!requestFocus()) {
            audioError(R.string.challenge_audio_record_error); return
        }
        activeAudioId = questionId
        previousTake = current.copy(
            phase = if (current.uri != null) AudioRecording.Phase.Review else AudioRecording.Phase.Ready,
            isPlaying = false,
            isBusy = false,
        )
        stopAfterStart = false
        startingRecording = true
        setAudio(questionId, current.copy(isBusy = true, isPlaying = false))
        audioJob = scope.launch {
            try {
                start()
                startingRecording = false
                waveformSamplePeriodMs = 100L
                nextWaveformSampleMs = 100L
                setAudio(
                    questionId,
                    current.copy(
                        phase = AudioRecording.Phase.Recording,
                        durationMs = 0,
                        positionMs = 0,
                        amplitudes = emptyList(),
                        isPlaying = false
                    )
                )
                if (stopAfterStart || !isScreenActive) {
                    stopRecording(questionId)
                    return@launch
                }
                while (isActive) {
                    delay(100.milliseconds)
                    val state = readAudio(questionId) ?: break
                    val elapsedMs = elapsedMs()
                    var samples = state.amplitudes
                    if (elapsedMs >= nextWaveformSampleMs) {
                        samples = samples + amplitude()
                        if (samples.size >= 128) {
                            samples = samples.chunked(2).map { it.max() }
                            waveformSamplePeriodMs *= 2
                        }
                        nextWaveformSampleMs = elapsedMs + waveformSamplePeriodMs
                    }
                    setAudio(
                        questionId,
                        state.copy(
                            durationMs = elapsedMs,
                            amplitudes = samples
                        )
                    )
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                startingRecording = false
                if (readAudio(questionId)?.phase == AudioRecording.Phase.Recording) {
                    stopRecording(questionId)
                    return@launch
                }
                setAudio(questionId, current.copy(isBusy = false, isPlaying = false))
                releaseFocus()
                audioError(R.string.challenge_audio_record_error)
            }
        }
    }

    fun stopRecording(questionId: Long) {
        val recording = readAudio(questionId) ?: return
        if (recording.phase != AudioRecording.Phase.Recording || recording.isBusy) return
        audioJob?.cancel()
        setAudio(questionId, recording.copy(isBusy = true))
        audioJob = scope.launch {
            try {
                val take = stop().copy(amplitudes = recording.amplitudes)
                delete(previousTake?.uri)
                previousTake = null
                setAudio(questionId, take)
                onRecorded(questionId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                setAudio(questionId, previousTake ?: AudioRecording())
                audioError(R.string.challenge_audio_record_error)
            } finally {
                releaseFocus()
            }
        }
    }

    fun interrupt() {
        val id = activeAudioId ?: return
        val audio = readAudio(id) ?: return
        if (startingRecording) {
            stopAfterStart = true
            return
        }
        if (audio.phase == AudioRecording.Phase.Recording) stopRecording(id)
        else {
            val position =
                runCatching { playbackPosition() }.getOrDefault(audio.positionMs)
            pausePlayback()
            audioJob?.cancel()
            setAudio(id, audio.copy(isPlaying = false, isBusy = false, positionMs = position))
        }
    }

    fun togglePlayback(questionId: Long) {
        val audio = readAudio(questionId) ?: return
        val uri = audio.uri ?: return
        if (audio.isBusy) return
        if (audio.isPlaying) {
            interrupt(); return
        }
        interrupt()
        if (!requestFocus()) {
            audioError(R.string.challenge_audio_play_error); return
        }
        activeAudioId = questionId
        setAudio(questionId, audio.copy(isBusy = true))
        try {
            play(
                uri, audio.positionMs.takeIf { it < audio.durationMs } ?: 0L,
                onStarted = {
                    setAudio(questionId, audio.copy(isPlaying = true))
                    audioJob = scope.launch {
                        try {
                            while (isActive && isPlaying()) {
                                val current = readAudio(questionId) ?: break
                                setAudio(
                                    questionId,
                                    current.copy(positionMs = playbackPosition())
                                )
                                delay(100.milliseconds)
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Exception) {
                            audioPlaybackFailed(questionId, audio)
                        }
                    }
                },
                onFinished = {
                    audioJob?.cancel()
                    setAudio(
                        questionId,
                        audio.copy(positionMs = audio.durationMs, isPlaying = false)
                    )
                    releaseFocus()
                },
                onError = { audioPlaybackFailed(questionId, audio) },
            )
        } catch (_: Exception) {
            audioPlaybackFailed(questionId, audio)
        }
    }

    private fun audioPlaybackFailed(questionId: Long, audio: AudioRecording) {
        stopPlayback()
        releaseFocus()
        setAudio(questionId, audio.copy(isBusy = false, isPlaying = false))
        audioError(R.string.challenge_audio_play_error)
    }

    private val lock = Any()
    private val files = mutableSetOf<File>()
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var recorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var startedAt = 0L
    private var player: MediaPlayer? = null
    private var playerUri: String? = null
    private var prepared = false
    private var focusRequest: AudioFocusRequest? = null
    @Volatile private var closed = false
    private var onInterrupted: (() -> Unit)? = null
    var permissionRequested: Boolean
        get() = preferences.microphonePermissionRequested
        set(value) { preferences.microphonePermissionRequested = value }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change < 0) onInterrupted?.invoke()
    }

    @Suppress("DEPRECATION")
    private fun requestFocus(): Boolean {
        val result = if (Build.VERSION.SDK_INT >= 26) {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                .setOnAudioFocusChangeListener(focusListener).build()
            focusRequest = request
            audioManager.requestAudioFocus(request)
        } else audioManager.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    @Suppress("DEPRECATION")
    private fun abandonFocus() {
        if (Build.VERSION.SDK_INT >= 26) focusRequest?.let(audioManager::abandonAudioFocusRequest)
        else audioManager.abandonAudioFocus(focusListener)
        focusRequest = null
    }

    @Suppress("DEPRECATION")
    private suspend fun start() = withContext(Dispatchers.IO) {
        synchronized(lock) {
            check(!closed && recorder == null)
            val file = File.createTempFile("challenge_audio_", ".m4a", context.cacheDir)
            files.add(file)
            val instance = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            try {
                instance.setAudioSource(MediaRecorder.AudioSource.MIC)
                instance.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                instance.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                instance.setAudioSamplingRate(44100)
                instance.setAudioEncodingBitRate(96000)
                instance.setOutputFile(file.absolutePath)
                instance.setOnErrorListener { _, _, _ -> onInterrupted?.invoke() }
                instance.prepare()
                ensureActive()
                check(!closed)
                instance.start()
                recorder = instance
                recordingFile = file
                startedAt = SystemClock.elapsedRealtime()
            } catch (error: Throwable) {
                runCatching { instance.release() }
                file.delete()
                throw error
            }
        }
    }

    private fun elapsedMs(): Long = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(0L)
    private fun amplitude(): Float = synchronized(lock) { (recorder?.maxAmplitude ?: 0) / 32767f }

    private suspend fun stop(): AudioRecording = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val instance = checkNotNull(recorder)
            val file = checkNotNull(recordingFile)
            recorder = null
            recordingFile = null
            try {
                instance.stop()
                check(file.length() > 0L)
                val metadata = MediaMetadataRetriever()
                val duration = try {
                    metadata.setDataSource(file.absolutePath)
                    metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                } finally { metadata.release() }
                check(duration > 0L)
                AudioRecording(phase = AudioRecording.Phase.Review, uri = file.toURI().toString(), durationMs = duration)
            } catch (error: Throwable) {
                file.delete()
                throw error
            } finally {
                runCatching { instance.release() }
            }
        }
    }

    private fun play(uri: String, positionMs: Long, onStarted: () -> Unit, onFinished: () -> Unit, onError: () -> Unit) {
        if (playerUri == uri && prepared) {
            checkNotNull(player).apply { seekTo(positionMs.toInt()); start() }
            onStarted()
            return
        }
        stopPlayback()
        check(!closed)
        val instance = MediaPlayer()
        player = instance
        playerUri = uri
        try {
            instance.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            instance.setDataSource(context, uri.toUri())
            instance.setOnPreparedListener {
                if (player === it && !closed) {
                    try {
                        prepared = true
                        it.seekTo(positionMs.coerceAtLeast(0).toInt())
                        it.start()
                        onStarted()
                    } catch (_: Exception) {
                        stopPlayback()
                        onError()
                    }
                }
            }
            instance.setOnCompletionListener { if (player === it) onFinished() }
            instance.setOnErrorListener { failed, _, _ ->
                if (player === failed) { stopPlayback(); onError() }
                true
            }
            instance.prepareAsync()
        } catch (error: Exception) {
            stopPlayback()
            throw error
        }
    }

    private fun playbackPosition(): Long = if (prepared) player?.currentPosition?.toLong() ?: 0L else 0L
    private fun isPlaying(): Boolean = prepared && player?.isPlaying == true
    private fun pausePlayback() {
        if (prepared) runCatching { player?.pause() } else stopPlayback()
        abandonFocus()
    }

    private fun stopPlayback() {
        val instance = player
        player = null
        prepared = false
        playerUri = null
        runCatching { instance?.release() }
    }

    private fun releaseFocus() = abandonFocus()
    fun sizeBytes(uri: String): Long = File(uri.toUri().path.orEmpty()).length()
    private fun delete(uri: String?) {
        uri?.let {
            val file = File(it.toUri().path.orEmpty())
            file.delete()
            files.remove(file)
        }
    }

    fun close() {
        if (closed) return
        closed = true
        audioJob?.cancel()
        onInterrupted = null
        val oldPlayer = player
        player = null
        prepared = false
        playerUri = null
        oldPlayer?.setOnPreparedListener(null)
        oldPlayer?.setOnCompletionListener(null)
        oldPlayer?.setOnErrorListener(null)
        applicationScope.launch {
            runCatching { oldPlayer?.release() }
            synchronized(lock) {
                runCatching { recorder?.release() }
                recorder = null
                recordingFile = null
                files.forEach { it.delete() }
                files.clear()
            }
            abandonFocus()
        }
    }
}
