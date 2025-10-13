package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadedItem
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IDownloadRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DownloadRepositoryUseCase @Inject constructor(private val iDownloadRepository: IDownloadRepository) {


    suspend fun getDownloadDetail(entityId: Long) = iDownloadRepository.getDownloadDetail(entityId)

    suspend fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean =
        iDownloadRepository.updateAsIsDownloadingStory(singleStory)

    fun updateAsPausedStory(singleStory: SingleStory): Boolean =
        iDownloadRepository.updateAsPausedStory(singleStory)


    suspend fun downloadStoryProgressively(
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int,
    ): Flow<Result<DownloadedItem>> {
        return iDownloadRepository.downloadStoryProgressively(
            singleStory,
            downloadRange,
            tryAgainCount
        )
    }

    fun getAllDownloadStories(): Flow<Result<List<SingleStory>>> =
        iDownloadRepository.getAllDownloadStories()

    suspend fun isDownloadedStory(entityId: Long): Boolean =
        iDownloadRepository.isDownloadedStory(entityId)

    suspend fun getStoryDownloadState(entityId: Long): DownloadState? =
        iDownloadRepository.getStoryDownloadState(entityId)

    suspend fun deleteDownloadedStory(story: SingleStory): Boolean {
        return iDownloadRepository.deleteDownloadedStory(story)
    }

    suspend fun getDownloadedStory(entityId: Long): SingleStory? {
        return iDownloadRepository.getDownloadedStory(entityId)
    }

    suspend fun getAllDownloadedEntityIds(): List<Long> =
        iDownloadRepository.getAllDownloadedEntityIds()


}