package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class VideoRepositoryUseCase @Inject constructor(private val iVideoRepository: IVideoRepository) {

    /**
     * Token
     */
    fun getToken(): String? = iVideoRepository.getToken()

    suspend fun refreshToken(): Result<String> = iVideoRepository.refreshToken()

    /**
     * Video
     */

    fun getDefaultQuality() = iVideoRepository.getDefaultQuality()

    suspend fun getVideo(videoId: Long) = iVideoRepository.getVideo(videoId)

    suspend fun getNextVideo(videoId: Long) = iVideoRepository.getNextVideo(videoId)

    suspend fun createPlayEvent(entityId: Long, postId: Long) =
        iVideoRepository.createPlayEvent(entityId, postId)

    suspend fun getRelatedVideos(videoId: Long, page: Int) =
        iVideoRepository.getRelatedVideos(videoId, page)

    suspend fun getHomePageVideos(page: Int) = iVideoRepository.getHomePageVideos(page)

    suspend fun getHomeData(page: Int) = iVideoRepository.getHomeData(page)

    suspend fun searchForVideo(page: Int, videoName: String) =
        iVideoRepository.searchForVideo(page, videoName)

    suspend fun getFreeVideos(page: Int, pageSize: Int = 50) =
        iVideoRepository.getFreeVideos(page, pageSize)

    suspend fun saveVideo(video: Video) = iVideoRepository.saveVideo(video)

    suspend fun getAllCachedVideo() = iVideoRepository.getAllCachedVideo()

    operator fun invoke() = iVideoRepository.getAllDownloadVideo()

    suspend fun isVideoExist(entityId: Long) = iVideoRepository.isVideoExist(entityId)

    suspend fun getVideoDownloadingId(entityId: Long) =
        iVideoRepository.getVideoDownloadingId(entityId)

    suspend fun removeVideo(video: Video) = iVideoRepository.removeVideo(video)

    suspend fun downloadRequest(entityId: Long, videoQuality: Int) =
        iVideoRepository.downloadRequest(entityId, videoQuality)

    suspend fun getDownloadingVideoLink(entityId: Long): String? =
        iVideoRepository.getDownloadingVideoLink(entityId)

    suspend fun getDownloadingVideoSize(entityId: Long): Long? =
        iVideoRepository.getDownloadingVideoSize(entityId)

    fun updateDownloadVideoAsDownloaded(entityId: Long):Boolean =
        iVideoRepository.updateDownloadVideoAsDownloaded(entityId)


    fun isExistNotCompletedVideo(): Boolean? =
        iVideoRepository.isExistNotCompletedVideo()




    /**
     * Stream
     */
    suspend fun registerVideoForStream(videoId: Long) =
        iVideoRepository.registerVideoForStream(videoId)

    suspend fun changeVideoForStream(videoId: Long, produceLink: String) =
        iVideoRepository.changeVideoForStream(videoId, produceLink)


    /**
     * Files path
     */
    fun getRootDirPath() = iVideoRepository.getRootDirPath()


}