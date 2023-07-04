package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IDownloadRepository
import ir.vidzy.domain.util.DownloadListener

class DownloadRepositoryUseCase(private val iDownloadRepository: IDownloadRepository) {


    suspend fun saveVideo(video: Video) = iDownloadRepository.saveVideo(video)

    suspend fun getAllCachedVideo() = iDownloadRepository.getAllCachedVideo()

    operator fun invoke() = iDownloadRepository.getAllDownloadVideo()

    suspend fun isVideoExist(entityId: Long) = iDownloadRepository.isVideoExist(entityId)

    suspend fun removeVideo(video: Video) = iDownloadRepository.removeVideo(video)

    fun updateDownloadVideoAsDownloaded(video: Video): Boolean =
        iDownloadRepository.updateDownloadVideoAsDownloaded(video)

    fun updateAsPausedVideo(video: Video): Boolean = iDownloadRepository.updateAsPausedVideo(video)

    fun updateAsErrorVideo(video: Video): Boolean = iDownloadRepository.updateAsPausedVideo(video)

    fun isExistNotCompletedVideo(): Boolean? =
        iDownloadRepository.isExistNotCompletedVideo()

    suspend fun isDownloadedVideo(entityId: Long): Boolean =
        iDownloadRepository.isDownloadedVideo(entityId)

    fun getNextDownloadingVideo(): Video? = iDownloadRepository.getNextDownloadingVideo()
    suspend fun getNextPlayingVideo(entityId: Long): Video? = iDownloadRepository.getNextPlayingVideo(entityId)

    fun updateAsIsDownloadingVideo(video: Video) =
        iDownloadRepository.updateAsIsDownloadingVideo(video)



    /**
     * api service
     */

    fun performDownloadVideo(video: Video, offset: Int, range: Int) =
        iDownloadRepository.performDownloadVideo(video, offset, range)

    suspend fun publishDownloadEvent(entityId: Long): Result<Unit> =
        iDownloadRepository.publishDownloadEvent(entityId)

    suspend fun downloadRequest(entityId: Long, videoQuality: Int) =
        iDownloadRepository.downloadRequest(entityId, videoQuality)

}