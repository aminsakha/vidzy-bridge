package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.StreamType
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

    suspend fun removeVideo(video: Video) = iVideoRepository.removeVideo(video)

    suspend fun downloadRequest(entityId: Long, videoQuality: Int) =
        iVideoRepository.downloadRequest(entityId, videoQuality)

    fun updateDownloadVideoAsDownloaded(video: Video): Boolean =
        iVideoRepository.updateDownloadVideoAsDownloaded(video)

    fun updateAsPausedVideo(video: Video): Boolean = iVideoRepository.updateAsPausedVideo(video)

    fun updateAsErrorVideo(video: Video): Boolean = iVideoRepository.updateAsPausedVideo(video)

    fun isExistNotCompletedVideo(): Boolean? =
        iVideoRepository.isExistNotCompletedVideo()

    suspend fun isDownloadedVideo(entityId: Long): Boolean =
        iVideoRepository.isDownloadedVideo(entityId)

    fun getNextDownloadingVideo(): Video? = iVideoRepository.getNextDownloadingVideo()

    fun updateAsIsDownloadingVideo(video: Video) =
        iVideoRepository.updateAsIsDownloadingVideo(video)

    fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int) =
        iVideoRepository.updateVideoDownloadedBytes(entityId, downloadedBytes)

    /**
     * Stream
     */
    suspend fun registerVideoForStream(videoId: Long, flavor: String) =
        iVideoRepository.registerVideoForStream(videoId, flavor)

    suspend fun changeVideoForStream(videoId: Long, produceLink: String) =
        iVideoRepository.changeVideoForStream(videoId, produceLink)

    suspend fun getVideoStreamState(videoHash: String) =
        iVideoRepository.getVideoStreamState(videoHash)

    /**
     * Files path
     */
    fun getRootDirPath() = iVideoRepository.getRootDirPath()

    suspend fun getFilmsBanners() = iVideoRepository.getFilmsBanners()

    suspend fun getAllFilms(filmName:String,page: Int, pageSize: Int) = iVideoRepository.getAllFilms(filmName,page, pageSize)
}