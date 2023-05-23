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

    suspend fun getHomeData(page: Int) : Result<List<HomeGroup>>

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

    /**
     * Stream
     */
    suspend fun registerVideoForStream(videoId: Long , flavor: String ): Result<Stream>

    suspend fun changeVideoForStream(videoId: Long, produceLink: String): Result<Stream>

    suspend fun getVideoStreamState(videoHash: String):Result<StreamState>

    suspend fun isVideoExist(entityId: Long): Boolean


    /**
     * Files path
     */
    fun getRootDirPath(): String?

    suspend fun getFilmsBanners(): Result<List<FilmBanner>>

    suspend fun getAllFilms(filmName:String,page: Int, pageSize: Int): Result<List<Video>>

}