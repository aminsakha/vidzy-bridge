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

    fun getDefaultQuality() = iVideoRepository.getDefaultQuality()

    suspend fun saveLastSeenVideo(video: Video) = iVideoRepository.saveLastSeenVideo(video)

    suspend fun getLastSeenVideo() = iVideoRepository.getLastSeenVideo()

    suspend fun getVideo(videoId: Long) = iVideoRepository.getVideo(videoId)

    suspend fun createPlayEvent(entityId: Long, postId: Long) = iVideoRepository.createPlayEvent(entityId, postId)

    suspend fun getRelatedVideos(videoId: Long, page: Int) = iVideoRepository.getRelatedVideos(videoId, page)

    suspend fun getMainPageQueryVideos(refresh: Boolean) = iVideoRepository.getMainPageQueryVideos(refresh)

    suspend fun getMainPageTagsVideos(refresh: Boolean) = iVideoRepository.getMainPageTagsVideos(refresh)

    suspend fun searchForVideo(page: Int, videoName: String) = iVideoRepository.searchForVideo(page, videoName)

}