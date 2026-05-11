package ir.vidzy.downloader.data

import ir.vidzy.domain.model.Video
import ir.vidzy.downloader.DownloadController
import ir.vidzy.downloader.domain.IDownloaderRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DownloaderRepository @Inject constructor(private val downloadController: DownloadController) :
    IDownloaderRepository {

    override val downloads: Flow<List<Video>>
        get() = downloadController.downloads.map { list -> list.map { it.toVideo() } }

    override val downloadUpdates: Flow<Video>
        get() = downloadController.downloadUpdates.map { it.toVideo() }

    override suspend fun refreshDownloads() {
        downloadController.refreshDownloads()
    }

    override suspend fun loadDownloads(): List<Video> =
        downloadController.loadDownloads().map { it.toVideo() }

    override suspend fun startDownload(videoModel: Video): Boolean {
        return downloadController.startDownload(videoModel)
    }

    override fun pauseDownload(entityId: Long) {
        downloadController.pauseDownload(entityId)
    }

    override fun resumeDownload(entityId: Long) {
        downloadController.resumeDownload(entityId)
    }

    override fun removeDownload(entityId: Long) {
        downloadController.removeDownload(entityId)
    }

    override suspend fun getDownload(entityId: Long): Video? {
        return downloadController.getDownload(entityId)?.toVideo()
    }

    override suspend fun isDownloadCompleted(entityId: Long): Boolean {
        return downloadController.isDownloadCompleted(entityId)
    }
}
