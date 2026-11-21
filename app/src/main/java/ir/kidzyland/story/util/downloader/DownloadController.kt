@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.util.downloader

import androidx.annotation.OptIn
import androidx.media3.exoplayer.offline.DownloadRequest
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.Story
import kotlinx.coroutines.flow.StateFlow

interface DownloadController {
    val downloads: StateFlow<kotlin.Result<List<DownloadEntry>>?>

    suspend fun changeProfile(change: suspend () -> Result<*>): Result<*>
    suspend fun clearDownloads(): Result<Unit>
    suspend fun refreshDownloads()
    suspend fun startDownload(story: Story): Result<Unit>
    suspend fun pauseDownload(id: String): Result<Unit>
    suspend fun resumeDownload(id: String): Result<Unit>
    suspend fun retryDownload(id: String): Result<Unit>
    suspend fun removeDownload(id: String): Result<Unit>
    suspend fun completedRequest(entityId: Long): DownloadRequest?
}
