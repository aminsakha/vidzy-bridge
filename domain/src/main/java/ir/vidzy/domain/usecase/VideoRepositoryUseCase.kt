package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ActivityInfo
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

    suspend fun publishMiddleViewEvent(entityId: Long) =
        iVideoRepository.publishMiddleViewEvent(entityId)

    suspend fun getRelatedVideos(videoId: Long, page: Int) =
        iVideoRepository.getRelatedVideos(videoId, page)

    suspend fun getHomePageVideos(page: Int) = iVideoRepository.getHomePageVideos(page)

    suspend fun getHomeData(page: Int) = iVideoRepository.getHomeData(page)

    suspend fun searchForVideo(page: Int, videoName: String) =
        iVideoRepository.searchForVideo(page, videoName)

    suspend fun searchFilm(page: Int, videoName: String) =
        iVideoRepository.searchFilm(page, videoName)

    suspend fun getFreeVideos(page: Int, pageSize: Int = 50) =
        iVideoRepository.getFreeVideos(page, pageSize)

    fun getAllowedEpisodeNumber() = iVideoRepository.getAllowedEpisodeNumber()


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
     * Download
     */

    suspend fun downloadRequest(entityId: Long, marketType: String) =
        iVideoRepository.downloadRequest(entityId, marketType)

    suspend fun publishDownloadEvent(entityId: Long) =
        iVideoRepository.publishDownloadEvent(entityId)

    /**
     * Films
     */

    suspend fun getFilmsBanners() = iVideoRepository.getFilmsBanners()

    suspend fun getAllFilms(filmName: String, page: Int, pageSize: Int) =
        iVideoRepository.getAllFilms(filmName, page, pageSize)


    fun getAllowedWatchTimeFilm() = iVideoRepository.getAllowedWatchTimeFilm()

    fun getFilmWatchTimeInterval(): Long = iVideoRepository.getFilmWatchTimeInterval()

    suspend fun saveWatchTime(entityId: Long, watchTime: Long, marketType: String) =
        iVideoRepository.saveWatchTime(entityId, watchTime, marketType)


    /**
     * activity info
     */
    suspend fun getUserActivityInfo(entityId: Long): Result<ActivityInfo> =
        iVideoRepository.getUserActivityInfo(entityId)

    suspend fun dislikeProduct(postId: Long, entityId: Long): Result<ActivityInfo> =
        iVideoRepository.dislikeProduct(postId, entityId)

    suspend fun likeProduct(postId: Long, entityId: Long): Result<ActivityInfo> =
        iVideoRepository.likeProduct(postId, entityId)

    suspend fun removeLikeProduct(postId: Long, entityId: Long): Result<ActivityInfo> =
        iVideoRepository.removeLikeProduct(postId, entityId)

    suspend fun removeDislikeProduct(postId: Long, entityId: Long): Result<ActivityInfo> =
        iVideoRepository.removeDislikeProduct(postId, entityId)
}