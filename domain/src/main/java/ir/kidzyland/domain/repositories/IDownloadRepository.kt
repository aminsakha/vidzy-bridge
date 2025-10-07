package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.DownloadDetailItem
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadState
import kotlinx.coroutines.flow.Flow

interface IDownloadRepository {

    suspend fun getDownloadDetail(entityId: Long): Result<DownloadDetailItem>

    suspend fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean

    fun updateAsPausedStory(singleStory: SingleStory): Boolean

    suspend fun downloadStoryProgressively(
        singleStory: SingleStory, downloadRange: Int,
        tryAgainCount: Int,
    ): Flow<Result<DownloadResponse>>

    fun getAllDownloadStories(): Flow<Result<List<SingleStory>>>

    suspend fun isDownloadedStory(entityId: Long): Boolean

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean

    suspend fun isStoryAllowedToDownload(): Boolean

    suspend fun checkStoryAllowedToDownload(): DownloadLicense

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?)

    fun getFreeDownloadLimitCount(): Int

    suspend fun getStoryDownloadState(entityId: Long): DownloadState?

    suspend fun getDownloadedStory(entityId: Long): SingleStory?

    suspend fun getAllDownloadedEntityIds(): List<Long>

}