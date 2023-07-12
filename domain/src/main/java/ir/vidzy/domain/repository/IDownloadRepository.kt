package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.DownloadVideo
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow

interface IDownloadRepository {

    suspend fun saveVideo(video: Video): Boolean

    suspend fun getAllCachedVideo(): Result<List<Video>>

    fun getAllDownloadVideo(): Flow<List<Video>>

    suspend fun removeVideo(video: Video):Boolean

    fun updateDownloadVideoAsDownloaded(video: Video):Boolean

    fun isExistNotCompletedVideo():Boolean?

    suspend fun isDownloadedVideo(entityId: Long):Boolean

    fun getNextDownloadingVideo(): Video?

    fun updateAsPausedVideo(video: Video): Boolean

    fun updateAsErrorVideo(video: Video): Boolean

    fun updateAsIsDownloadingVideo(video: Video):Boolean

    fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean

    suspend fun isVideoExist(entityId: Long): Boolean

    suspend fun getNextPlayingVideo(entityId: Long): Video?

    /**
     * api service
     */

    fun performDownloadVideo(video: Video,offset: Int, range: Int):Flow<Result<DownloadVideo>>

    suspend fun publishDownloadEvent(entityId: Long) : Result<Unit>

    suspend fun downloadRequest(entityId: Long, videoQuality: Int): Result<DownloadStream>

}