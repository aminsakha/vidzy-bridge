package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup

interface IVideoRepository {

    /**
     * Token
     */
    fun getToken(): String?

    suspend fun refreshToken(): Result<String>

    /**
     * Video
     */
    suspend fun saveLastSeenVideo(video: Video)

    suspend fun getLastSeenVideo(): Video?

    suspend fun getVideoHash(videoId: Long): Result<String>

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>>

    suspend fun getMainPageQueryVideos(refresh: Boolean): Result<List<VideoGroup>>

    suspend fun getMainPageTagsVideos(refresh: Boolean): Result<List<VideoGroup>>

    suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>>

    /**
     * Fav and unFav
     */

    suspend fun getFavourites(pageNum: Int, pageSize: Int): Result<List<Video>>

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit>

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit>
}