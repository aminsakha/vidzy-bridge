package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ActivityInfo
import ir.vidzy.domain.model.FilmBanner
import ir.vidzy.domain.model.HomeGroup
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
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
    suspend fun getVideo(videoId: Long): Result<Video>

    suspend fun getNextVideo(videoId: Long): Result<Video>

    suspend fun createPlayEvent(entityId: Long, postId: Long)

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>>

    fun getRelatedVideosPaging(videoId: Long, pageSize: Int): Flow<PagingData<Video>>

    suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>>

    fun searchForVideoPaging(pageSize: Int, name: String): Flow<PagingData<Video>>

    suspend fun searchFilm(page: Int, videoName: String): Result<List<Video>>

    suspend fun getHomeData(page: Int): Result<List<HomeGroup>>

    fun getAllowedEpisodeNumber(): String?

    fun getFilmWatchTimeInterval(): Long


    /**
     * Stream
     */
    suspend fun registerVideoForStream(videoId: Long, flavor: String): Result<Stream>

    /**
     * User can watch video?
     */
    suspend fun userCanWatch(entityId: Long, flavor: String): Result<Boolean>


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

    fun getAllFilmsPaging(pageSize: Int): Flow<PagingData<Video>>

    fun getAllowedWatchTimeFilm(): String?

    suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String
    ): Result<Boolean>

    suspend fun getUserActivityInfo(entityId: Long): Result<ActivityInfo>

    suspend fun dislikeProduct(
        postId: Long
    ): Result<Unit>

    suspend fun likeProduct(
        postId: Long
    ): Result<Unit>

    suspend fun removeLikeProduct(
        postId: Long
    ): Result<Unit>

    suspend fun removeDislikeProduct(
        postId: Long
    ): Result<Unit>

    suspend fun getVideoListByTag(
        tags: List<String>,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Video>>

    fun getVideoListByTagPaging(
        tags: List<String>,
        pageSize: Int = 30
    ): Flow<PagingData<Video>>

}
