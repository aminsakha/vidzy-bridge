package ir.vidzy.downloader.domain

import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface IDownloaderRepository {
    val downloads: Flow<List<Video>>
    val downloadUpdates: Flow<Video>

    suspend fun refreshDownloads()

    suspend fun loadDownloads(): List<Video>

    suspend fun startDownload(videoModel: Video): Boolean

    fun pauseDownload(entityId: Long)

    fun resumeDownload(entityId: Long)

    fun removeDownload(entityId: Long)

    suspend fun getDownload(entityId: Long): Video?

    suspend fun isDownloadCompleted(entityId: Long): Boolean
}
