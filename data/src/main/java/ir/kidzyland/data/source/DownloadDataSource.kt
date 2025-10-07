package ir.kidzyland.data.source

import ir.kidzy.logger.Logger
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.source.cache.CachedDownloadDataSource
import ir.kidzyland.data.source.remote.RemoteDownloadDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadDetailItem
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.toDownloadState
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DownloadDataSource @Inject constructor(
    private val remoteDownloadDataSource: RemoteDownloadDataSource,
    private val cachedDownloadDataSource: CachedDownloadDataSource,
    private val refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase
) {

    suspend fun refreshToken(): Result<String> =
        refreshUserTokenRepositoryUseCase.refreshToken()

    private suspend fun saveDownloadingStory(singleStory: SingleStory) {
        return cachedDownloadDataSource.saveDownloadedStory(singleStory)
    }

    fun updateAsIsDownloadingStory(
        singleStory: SingleStory
    ): Boolean {
        return cachedDownloadDataSource.updateDownloadStoryEntity(singleStory)
    }

    suspend fun getDownloadDetail(entityId: Long): Result<DownloadDetailItem> =
        remoteDownloadDataSource.getDownloadDetail(entityId)

    fun updateAsPausedStory(singleStory: SingleStory): Boolean {
        singleStory.downloadState = DownloadState.IS_PAUSED
        return cachedDownloadDataSource.updateDownloadStoryEntity(singleStory)
    }

    private fun updateDownloadingStoryEntity(singleStory: SingleStory): Boolean {
        return cachedDownloadDataSource.updateDownloadStoryEntity(singleStory)
    }

    suspend fun downloadStoryProgressively(
        story: SingleStory,
        chunkSize: Int,
        maxRetryCount: Int,
    ): Flow<Result<DownloadResponse>> = flow {
        Logger.d("downloadStoryProgressively", "Flow started")

        var downloadedBytes = story.downloadedBytes.toInt()
        var offset = downloadedBytes
        var currentChunkSize = calculateChunkSize(story.size!!.toInt(), downloadedBytes, chunkSize)
        var retryCounter = 0
        val storySize = story.size!!.toInt()

        story.downloadState = DownloadState.IS_DOWNLOADING
        saveDownloadingStory(story)

        while (offset < storySize) {
            val rangeHeader = "$offset-$currentChunkSize"

            when (val result = remoteDownloadDataSource.getNewChunk(story.downloadLink!!, rangeHeader)) {
                is Result.Success -> {
                    retryCounter = 0
                    downloadedBytes += result.data.size
                    story.downloadedBytes = downloadedBytes.toLong()

                    Logger.d("downloadStoryProgressively", "Downloaded so far: $downloadedBytes / $storySize")

                    // Check if story is fully downloaded
                    if (story.downloadedBytes >= storySize) {
                        story.downloadState = DownloadState.DOWNLOAD_COMPLETED
                        updateDownloadingStoryEntity(story)
                        Logger.d("downloadStoryProgressively", "Story download completed!")

                        emit(Result.Success(DownloadResponse(story, result.data)))
                        break
                    }

                    // Adjust chunk size for the last remaining bytes
                    currentChunkSize = calculateChunkSize(storySize, downloadedBytes, chunkSize)
                    offset += currentChunkSize

                    story.downloadState = DownloadState.IS_DOWNLOADING
                    updateDownloadingStoryEntity(story)
                    Logger.d("downloadStoryProgressively", "Story is still downloading...")

                    emit(Result.Success(DownloadResponse(story, result.data)))
                }

                is Result.Error -> {
                    Logger.d("downloadStoryProgressively", "Download failed: ${result.error}")

                    if (result.error == Error.TokenExpired) {
                        when (val refreshResult = refreshToken()) {
                            is Result.Success -> continue // retry with new token
                            else -> {
                                updateAsPausedStory(story)
                                emit(Result.Error(Error.Unknown))
                                break
                            }
                        }
                    }

                    delay(2000)
                    retryCounter++

                    Logger.d("downloadStoryProgressively", "Retry #$retryCounter")

                    if (retryCounter > maxRetryCount) {
                        updateAsPausedStory(story)
                        emit(Result.Error(result.error))
                        break
                    }
                }
            }
        }
    }

    private fun calculateChunkSize(
        storySize: Int,
        downloadedBytes: Int,
        defaultChunkSize: Int
    ): Int {
        val remaining = storySize - downloadedBytes
        return if (remaining < defaultChunkSize) remaining else defaultChunkSize
    }

    fun getAllDownloadStories(): Flow<Result<List<SingleStory>>> {
        return cachedDownloadDataSource.getAllDownloadStories()
    }

    suspend fun getStoryDownloadState(entityId: Long): DownloadState? {
        return cachedDownloadDataSource.getDownloadedStory(entityId)?.downloadState?.toDownloadState<DownloadState>()
    }

    suspend fun isStoryAllowedToDownload(): Boolean {
        return cachedDownloadDataSource.isStoryAllowedToDownload()
    }

    suspend fun checkStoryAllowedToDownload(): DownloadLicense {
        return DownloadLicense(
            cachedDownloadDataSource.isStoryAllowedToDownload(),
            cachedDownloadDataSource.getFreeDownloadLimitCount()
        )
    }

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        if (freeDownloadLimitCount == null) return

        cachedDownloadDataSource.setFreeDownloadLimitCount(freeDownloadLimitCount)
    }

    fun getFreeDownloadLimitCount(): Int {
        return cachedDownloadDataSource.getFreeDownloadLimitCount()
    }

    suspend fun isDownloadedStory(entityId: Long): Boolean {
        return cachedDownloadDataSource.isDownloadedStory(entityId)
    }

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean {
        return cachedDownloadDataSource.deleteDownloadedStory(singleStory)
    }

    suspend fun getDownloadedStory(entityId: Long): SingleStory? {
        return cachedDownloadDataSource.getDownloadedStory(entityId)?.toDomain()
    }

    suspend fun getAllDownloadedEntityIds() = cachedDownloadDataSource.getAllDownloadedEntityIds()


}
