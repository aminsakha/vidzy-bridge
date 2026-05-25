package ir.kidzyland.story.util.recordAudio

import android.Manifest
import android.media.*
import androidx.annotation.RequiresPermission
import androidx.lifecycle.MutableLiveData
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.*

@Suppress("BlockingMethodInNonBlockingContext")
class AudioRecorderManager(private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)) {

    private val sampleRate = 44100
    private val channel = AudioFormat.CHANNEL_IN_MONO
    private val encoding = AudioFormat.ENCODING_PCM_16BIT
    private var recordingStartTime = 0L

    private var audioRecord: AudioRecord? = null
    private var outputStream: FileOutputStream? = null
    val currentFileSize: MutableLiveData<Long> = MutableLiveData()
    val currentFileSizePercent: MutableLiveData<Float> = MutableLiveData(0f)
    val audioTime: MutableLiveData<Long> = MutableLiveData()

    @Volatile private var isRecording = false
    @Volatile private var isPaused = false

    @Volatile private var recordedMillisBeforePause: Long = 0

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun startRecording(outputFile: File, maxSizeBytes: Long = 5242880, onError: (String) -> Unit) {
        try {
            recordingStartTime = System.currentTimeMillis()
            val minBuf = AudioRecord.getMinBufferSize(sampleRate, channel, encoding)
            if (minBuf <= 0) {
                onError("Invalid buffer size")
                return
            }

            // Clean previous session
            audioRecord?.release()
            outputStream?.close()

            audioRecord =
                AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, channel, encoding, minBuf)

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                onError("AudioRecord init failed")
                return
            }

            outputStream = FileOutputStream(outputFile)

            audioRecord?.startRecording()
            isRecording = true
            isPaused = false

            scope.launch(Dispatchers.IO) {
                val buffer = ByteArray(minBuf)
                try {
                    while (isRecording) {
                        if (isPaused) {
                            delay(50)
                            continue
                        }

                        val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                        if (read > 0) {
                            outputStream?.write(buffer, 0, read)
                        }

                        val currentSize = getCurrentRecordedSize(outputFile)
                        currentFileSize.postValue(currentSize)
                        currentFileSizePercent.postValue(
                            (currentSize.toDouble() / maxSizeBytes).toFloat()
                        )
                        val elapsedMillis =
                            if (isPaused) {
                                recordedMillisBeforePause
                            } else {
                                val currentElapsed = System.currentTimeMillis() - recordingStartTime
                                recordedMillisBeforePause + currentElapsed
                            }
                        audioTime.postValue(elapsedMillis)

                        if (currentSize >= maxSizeBytes) {
                            isRecording = false
                        }
                    }
                } catch (e: Exception) {
                    onError(e.message ?: "recording error")
                } finally {
                    safeStopRecorder()
                }
            }
        } catch (e: Exception) {
            onError(e.message ?: "startRecording error")
        }
    }

    private fun getCurrentRecordedSize(file: File): Long {
        return file.length()
    }

    private fun safeStopRecorder() {
        try {
            audioRecord?.let { rec ->
                if (rec.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    rec.stop()
                }
                rec.release()
            }
        } catch (_: IllegalStateException) {} catch (_: Exception) {}

        audioRecord = null

        try {
            outputStream?.flush()
            outputStream?.close()
        } catch (_: Exception) {}
        outputStream = null
    }

    fun stopRecording(pcmFile: File): File {
        isRecording = false
        safeStopRecorder()
        recordedMillisBeforePause = 0
        return convertPcmToWav(pcmFile)
    }

    fun stopRecodingBeforeListening() {
        isRecording = false
        safeStopRecorder()
        recordedMillisBeforePause = 0
    }

    fun pauseRecording() {
        if (!isPaused) {
            recordedMillisBeforePause += System.currentTimeMillis() - recordingStartTime
            isPaused = true
        }
    }

    fun resumeRecording() {
        if (isPaused) {
            recordingStartTime = System.currentTimeMillis()
            isPaused = false
        }
    }

    fun resetObservableState() {
        recordedMillisBeforePause = 0
        isPaused = false
        audioTime.postValue(0L)
        currentFileSize.postValue(0L)
        currentFileSizePercent.postValue(0f)
    }

    // --- PCM → WAV ---
    private fun convertPcmToWav(pcmFile: File): File {
        val wavFile = File(pcmFile.parent, pcmFile.nameWithoutExtension + ".wav")
        val pcmData = pcmFile.readBytes()
        val totalDataLen = pcmData.size + 36
        val channels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * channels * bitsPerSample / 8

        val header = ByteArray(44)

        // RIFF HEADER
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()

        writeInt(header, 4, totalDataLen)
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()

        // fmt chunk
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        writeInt(header, 16, 16)
        writeShort(header, 20, 1) // PCM
        writeShort(header, 22, channels)
        writeInt(header, 24, sampleRate)
        writeInt(header, 28, byteRate)
        writeShort(header, 32, (channels * bitsPerSample / 8))
        writeShort(header, 34, bitsPerSample)

        // data chunk
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        writeInt(header, 40, pcmData.size)

        wavFile.outputStream().use {
            it.write(header)
            it.write(pcmData)
        }

        pcmFile.delete()
        return wavFile
    }

    private fun writeInt(arr: ByteArray, offset: Int, value: Int) {
        arr[offset] = (value and 0xff).toByte()
        arr[offset + 1] = ((value shr 8) and 0xff).toByte()
        arr[offset + 2] = ((value shr 16) and 0xff).toByte()
        arr[offset + 3] = ((value shr 24) and 0xff).toByte()
    }

    private fun writeShort(arr: ByteArray, offset: Int, value: Int) {
        arr[offset] = (value and 0xff).toByte()
        arr[offset + 1] = ((value shr 8) and 0xff).toByte()
    }
}
