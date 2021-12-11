package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

    suspend fun getVideo(videoId: Long) = iVideoRepository.getVideo(videoId)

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

    /**
     * Room database
     */

    suspend fun insertFav(postId: Long) = iVideoRepository.insertFav(postId)

    suspend fun deleteFav(postId: Long) = iVideoRepository.deleteFav(postId)

    suspend fun insertAllFav(postIds: List<Long>) = iVideoRepository.insertAllFav(postIds)

    suspend fun getAllFavFromDb() = iVideoRepository.getAllFavFromDb()

    suspend fun isFav (postId: Long) = iVideoRepository.isFav(postId)

    suspend fun deleteAllFav() = iVideoRepository.deleteAllFav()


}