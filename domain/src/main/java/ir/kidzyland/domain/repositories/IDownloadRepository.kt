package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadedItem
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.DownloadDetailItem
import ir.kidzyland.domain.models.DownloadState
import kotlinx.coroutines.flow.Flow

interface IDownloadRepository {

    suspend fun getDownloadDetail(entityId: Long): Result<DownloadDetailItem>

    suspend fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean

    fun updateAsPausedStory(singleStory: SingleStory): Boolean

    suspend fun downloadStoryProgressively(
        singleStory: SingleStory, downloadRange: Int,
        tryAgainCount: Int,
    ): Flow<Result<DownloadedItem>>

    fun getAllDownloadStories(): Flow<Result<List<SingleStory>>>

    suspend fun isDownloadedStory(entityId: Long): Boolean

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean

    suspend fun getStoryDownloadState(entityId: Long): DownloadState?

    suspend fun getDownloadedStory(entityId: Long): SingleStory?

    suspend fun getAllDownloadedEntityIds(): List<Long>

}