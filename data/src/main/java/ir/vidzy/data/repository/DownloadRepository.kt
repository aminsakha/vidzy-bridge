package ir.vidzy.data.repository

import ir.vidzy.data.source.DownloadDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.DownloadVideo
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IDownloadRepository
import ir.vidzy.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DownloadRepository @Inject constructor(private val downloadDataSource: DownloadDataSource) :
    IDownloadRepository {


    override suspend fun saveVideo(video: Video): Boolean {
        return downloadDataSource.saveVideo(video)
    }

    override suspend fun getAllCachedVideo(): Result<List<Video>> {
        return downloadDataSource.getAllCachedVideo()
    }

    override fun getAllDownloadVideo(): Flow<List<Video>> {
        return downloadDataSource.getAllDownloadVideo()
    }

    override suspend fun removeVideo(video: Video): Boolean {
        return downloadDataSource.removeVideo(video)
    }

    override suspend fun downloadRequest(
        entityId: Long,
        videoQuality: Int
    ): Result<DownloadStream> {
        return downloadDataSource.downloadRequest(entityId, videoQuality)
    }

    override fun updateDownloadVideoAsDownloaded(video: Video): Boolean {
        return downloadDataSource.updateDownloadVideoAsDownloaded(video)
    }

    override fun isExistNotCompletedVideo(): Boolean? {
        return downloadDataSource.isExistNotCompletedVideo()
    }

    override suspend fun isDownloadedVideo(entityId: Long): Boolean {
        return downloadDataSource.isDownloadedVideo(entityId)
    }

    override suspend fun isVideoExist(entityId: Long): Boolean {
        return downloadDataSource.isVideoExist(entityId)
    }

    override suspend fun getNextPlayingVideo(entityId: Long): Video? {
        return downloadDataSource.getNextPlayingVideo(entityId)
    }

    override fun performDownloadVideo(video: Video,offset: Int, range: Int):Flow<Result<DownloadVideo>> {
        return downloadDataSource.performDownloadVideo(video,offset, range)
    }

    override suspend fun publishDownloadEvent(entityId: Long) : Result<Unit> {
        return downloadDataSource.publishDownloadEvent(entityId)
    }

    override fun getNextDownloadingVideo(): Video? {
        return downloadDataSource.getNextDownloadingVideo()
    }

    override fun updateAsPausedVideo(video: Video): Boolean {
        return downloadDataSource.updateAsPausedVideo(video)
    }

    override fun updateAsErrorVideo(video: Video): Boolean {
        return downloadDataSource.updateAsErrorVideo(video)
    }

    override fun updateAsIsDownloadingVideo(video: Video): Boolean {
        return downloadDataSource.updateAsIsDownloadingVideo(video)
    }

    override fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
        return downloadDataSource.updateVideoDownloadedBytes(entityId, downloadedBytes)
    }
}