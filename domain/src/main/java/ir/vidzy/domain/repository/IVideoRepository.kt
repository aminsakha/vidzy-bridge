package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*
import kotlinx.coroutines.flow.Flow


interface IVideoRepository {

    /**
     * Token
     */
    fun getToken(): String?

    suspend fun refreshToken(): Result<String>

    /**
     * Video
     */
    fun getDefaultQuality(): String

    suspend fun getVideo(videoId: Long): Result<Video>

    suspend fun getNextVideo(videoId: Long): Result<Video>

    suspend fun createPlayEvent(entityId: Long, postId: Long)

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>>

    suspend fun getHomePageVideos(page: Int): Result<List<VideoGroup>>

    suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>>

    suspend fun getFreeVideos(page: Int, pageSize: Int): Result<List<Video>>

    suspend fun getHomeData(page: Int): Result<List<HomeGroup>>

    suspend fun saveVideo(video: Video): Boolean

    suspend fun getAllCachedVideo(): Result<List<Video>>

    suspend fun getVideoDownloadingId(entityId: Long): String?

    fun getAllDownloadVideo(): Flow<List<Video>>

    suspend fun removeVideo(video: Video):Boolean

    suspend fun downloadRequest(entityId: Long, videoQuality: Int): Result<DownloadStream>

    fun updateDownloadVideoAsDownloaded(entityId: Long):Boolean

    fun isExistNotCompletedVideo():Boolean?

    /**
     * Stream
     */
    suspend fun registerVideoForStream(videoId: Long): Result<Stream>

    suspend fun changeVideoForStream(videoId: Long, produceLink: String): Result<Stream>

    suspend fun isVideoExist(entityId: Long): Boolean

    fun getDownloadingVideoLink(entityId: Long): String?

    fun getDownloadingVideoSize(entityId: Long): Long?




    /**
     * Files path
     */
    fun getRootDirPath(): String?


}