package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.DownloadDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.DownloadDetailItem
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.repositories.IDownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DownloadRepository @Inject constructor(private val downloadDataSource: DownloadDataSource) :
    IDownloadRepository {

    override suspend fun getDownloadDetail(entityId: Long): Result<DownloadDetailItem> {
        return downloadDataSource.getDownloadDetail(entityId)
    }

    override suspend fun updateAsIsDownloadingStory(
        singleStory: SingleStory
    ): Boolean {
        return downloadDataSource.updateAsIsDownloadingStory(singleStory)
    }

    override fun updateAsPausedStory(singleStory: SingleStory): Boolean {
        return downloadDataSource.updateAsPausedStory(singleStory)
    }

    override suspend fun downloadStoryProgressively(
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int
    ): Flow<Result<DownloadResponse>> {
        return downloadDataSource.downloadStoryProgressively(
            singleStory,
            downloadRange,
            tryAgainCount
        )
    }

    override fun getAllDownloadStories(): Flow<Result<List<SingleStory>>> {
        return downloadDataSource.getAllDownloadStories()
    }

    override suspend fun getStoryDownloadState(entityId: Long): DownloadState? {
        return downloadDataSource.getStoryDownloadState(entityId)
    }

    override suspend fun isDownloadedStory(entityId: Long): Boolean {
        return downloadDataSource.isDownloadedStory(entityId)
    }

    override suspend fun isStoryAllowedToDownload(): Boolean {
        return downloadDataSource.isStoryAllowedToDownload()
    }

    override suspend fun checkStoryAllowedToDownload(): DownloadLicense {
        return downloadDataSource.checkStoryAllowedToDownload()
    }

    override fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        downloadDataSource.updateDownloadLimitCount(freeDownloadLimitCount)
    }

    override fun getFreeDownloadLimitCount(): Int {
        return downloadDataSource.getFreeDownloadLimitCount()
    }

    override suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean {
        return downloadDataSource.deleteDownloadedStory(singleStory)
    }

    override suspend fun getDownloadedStory(entityId: Long) =
        downloadDataSource.getDownloadedStory(entityId)

    override suspend fun getAllDownloadedEntityIds(): List<Long> {
        return downloadDataSource.getAllDownloadedEntityIds()
    }
}