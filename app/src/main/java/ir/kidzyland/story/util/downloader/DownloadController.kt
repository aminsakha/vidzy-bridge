package ir.kidzyland.story.util.downloader

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import ir.kidzyland.story.model.StoryModel
@OptIn(UnstableApi::class)
interface DownloadController {

    val downloads: StateFlow<List<Download>>
    val downloadUpdates: Flow<Download>

    suspend fun refreshDownloads()
    suspend fun loadDownloads(): List<Download>

    suspend fun startDownload(storyModel: StoryModel): Boolean
    fun pauseDownload(entityId: Long)
    fun resumeDownload(entityId: Long)
    fun removeDownload(entityId: Long)

    suspend fun getDownload(entityId: Long): Download?
    suspend fun isDownloadCompleted(entityId: Long): Boolean
}
