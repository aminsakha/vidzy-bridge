package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow

interface IDownloadRepository {


    suspend fun saveVideo(video: Video): Boolean

    suspend fun getAllCachedVideo(): Result<List<Video>>

    fun getAllDownloadVideo(): Flow<List<Video>>

    suspend fun removeVideo(video: Video):Boolean

    suspend fun downloadRequest(entityId: Long, videoQuality: Int): Result<DownloadStream>

    fun updateDownloadVideoAsDownloaded(video: Video):Boolean

    fun isExistNotCompletedVideo():Boolean?

    suspend fun isDownloadedVideo(entityId: Long):Boolean

    fun getNextDownloadingVideo(): Video?

    fun updateAsPausedVideo(video: Video): Boolean

    fun updateAsErrorVideo(video: Video): Boolean

    fun updateAsIsDownloadingVideo(video: Video):Boolean

    fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean

    suspend fun isVideoExist(entityId: Long): Boolean

    fun getRootDirPath(): String?

    suspend fun performDownloadVideo(video: Video, downloadListener: DownloadListener):Result<Video>


}