package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class VideoRepositoryUseCase @Inject constructor(private val iVideoRepository: IVideoRepository){

    /**
     * Token
     */
    fun getToken(): String? = iVideoRepository.getToken()

    suspend fun refreshToken(): Result<String> = iVideoRepository.refreshToken()

    /**
     * Video
     */

    suspend fun saveLastSeenVideo(video: Video) = iVideoRepository.saveLastSeenVideo(video)

    suspend fun getLastSeenVideo() = iVideoRepository.getLastSeenVideo()

    suspend fun getVideoHash(videoId: Long) = iVideoRepository.getVideoHash(videoId)

    suspend fun getRelatedVideos(videoId: Long, page: Int) = iVideoRepository.getRelatedVideos(videoId, page)

    suspend fun getMainPageQueryVideos(refresh: Boolean) = iVideoRepository.getMainPageQueryVideos(refresh)

    suspend fun getMainPageTagsVideos(refresh: Boolean) = iVideoRepository.getMainPageTagsVideos(refresh)

    suspend fun searchForVideo(page: Int, videoName: String) = iVideoRepository.searchForVideo(page, videoName)

    /**
     * Fav and unFav
     */

    suspend fun getFavourites(pageNum: Int, pageSize: Int = 30) = iVideoRepository.getFavourites(pageNum, pageSize)

    suspend fun addToFavourites(entityId: Long, postId: Long) = iVideoRepository.addToFavourites(entityId, postId)

    suspend fun removeFromFavourites(entityId: Long, postId: Long) = iVideoRepository.removeFromFavourites(entityId, postId)
}