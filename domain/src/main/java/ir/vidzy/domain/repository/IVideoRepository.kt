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

    suspend fun searchFilm(page: Int, videoName: String): Result<List<Video>>

    suspend fun getFreeVideos(page: Int, pageSize: Int): Result<List<Video>>

    suspend fun getHomeData(page: Int): Result<List<HomeGroup>>

    suspend fun publishMiddleViewEvent(entityId: Long)

    fun getAllowedEpisodeNumber(): String?

    fun getFilmWatchTimeInterval(): Long


    /**
     * Stream
     */
    suspend fun registerVideoForStream(videoId: Long, flavor: String): Result<Stream>

    suspend fun changeVideoForStream(videoId: Long, produceLink: String): Result<Stream>

    suspend fun getVideoStreamState(videoHash: String): Result<StreamState>

    /**
     * Download
     */

    suspend fun downloadRequest(entityId: Long, marketType: String): Result<Boolean>

    suspend fun publishDownloadEvent(entityId: Long)


    /**
     * Files path
     */

    suspend fun getFilmsBanners(): Result<List<FilmBanner>>

    suspend fun getAllFilms(filmName: String, page: Int, pageSize: Int): Result<List<Video>>

    fun getAllowedWatchTimeFilm(): String?

    suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String
    ): Result<Boolean>

    suspend fun getUserActivityInfo(entityId: Long): Result<ActivityInfo>

    suspend fun dislikeProduct(postId: Long, entityId: Long): Result<ActivityInfo>

    suspend fun likeProduct(postId: Long, entityId: Long): Result<ActivityInfo>

    suspend fun removeLikeProduct(postId: Long, entityId: Long): Result<ActivityInfo>

    suspend fun removeDislikeProduct(postId: Long, entityId: Long): Result<ActivityInfo>

}