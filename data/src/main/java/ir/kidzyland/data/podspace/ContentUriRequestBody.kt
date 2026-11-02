package ir.kidzyland.data.podspace

import android.content.ContentResolver
import android.net.Uri
import ir.kidzyland.domain.base.Error
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import okhttp3.MediaType
import okhttp3.RequestBody
import okio.Buffer
import okio.BufferedSink
import okio.ForwardingSink
import okio.buffer
import java.io.IOException

internal class ContentUriRequestBody(
    private val resolver: ContentResolver,
    private val uri: Uri,
    private val mimeType: MediaType?,
    private val size: Long,
    private val maxSize: Long,
    private val job: Job,
    private val onProgress: (Int) -> Unit,
) : RequestBody() {
    override fun contentType() = mimeType

    override fun contentLength() = size

    override fun isOneShot() = true

    override fun writeTo(sink: BufferedSink) {
        val input = resolver.openInputStream(uri) ?: throw IOException(Error.NoFile)
        input.use {
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var written = 0L
            var uploaded = 0L
            var percentage = -1
            val progressSink = object : ForwardingSink(sink) {
                override fun write(source: Buffer, byteCount: Long) {
                    job.ensureActive()
                    super.write(source, byteCount)
                    sink.emitCompleteSegments()
                    uploaded += byteCount
                    val progress = ((uploaded.toDouble() / size) * 100).toInt().coerceIn(0, 99)
                    if (progress != percentage) {
                        percentage = progress
                        onProgress(progress)
                    }
                }
            }.buffer()
            while (true) {
                job.ensureActive()
                val count = it.read(buffer)
                if (count == -1) break
                written += count
                if (written > maxSize) throw IOException(Error.FileTooLarge)
                if (written > size) throw IOException(Error.NoFile)
                progressSink.write(buffer, 0, count)
            }
            if (written != size) throw IOException(Error.NoFile)
            progressSink.flush()
            onProgress(100)
        }
    }
}
