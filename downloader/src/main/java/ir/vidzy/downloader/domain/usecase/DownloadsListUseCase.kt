package ir.vidzy.downloader.domain.usecase

import androidx.media3.exoplayer.offline.Download
import ir.vidzy.downloader.DownloadController
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class DownloadsListUseCase @Inject constructor(private val downloadController: DownloadController) {
    operator fun invoke(): Flow<List<Download>> {
        return downloadController.downloads
    }
}
