package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class VideoRepositoryUseCase @Inject constructor(private val iVideoRepository: IVideoRepository){

    suspend fun saveLastSeenVideo(video: Video) = iVideoRepository.saveLastSeenVideo(video)

    suspend fun getLastSeenVideo() = iVideoRepository.getLastSeenVideo()

    suspend fun getRelatedVideos(videoId: Long) = iVideoRepository.getRelatedVideos(videoId)

    suspend fun getMainPageQueryVideos() = iVideoRepository.getMainPageQueryVideos()

    suspend fun getMainPageTagsVideos() = iVideoRepository.getMainPageTagsVideos()
}