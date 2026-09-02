package ir.vidzy.downloader

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@OptIn(UnstableApi::class)
interface DownloadController {

    val downloads: StateFlow<List<Download>>
    val downloadUpdates: Flow<Download>

    suspend fun refreshDownloads()

    suspend fun loadDownloads(): List<Download>

    suspend fun startDownload(videoModel: Video, downloadUrl: String, flavor: String): Boolean

    fun pauseDownload(entityId: Long)

    fun resumeDownload(entityId: Long, flavor: String)

    fun removeDownload(entityId: Long)

    suspend fun getDownload(entityId: Long): Download?

    suspend fun isDownloadCompleted(entityId: Long): Boolean
}
