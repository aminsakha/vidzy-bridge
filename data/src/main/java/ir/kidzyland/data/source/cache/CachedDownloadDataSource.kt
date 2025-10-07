package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.DownloadStoryDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toDownloadEntity
import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.FileUtil
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CachedDownloadDataSource @Inject constructor(
    private val downloadedStoryDAO: DownloadStoryDAO,
    private val fileUtil: FileUtil,
    private val preferences: StoryPreferences
) {

    // --- helpers ---
    private fun rowsToSuccess(rows: Int): Boolean = rows > 0

    fun updateDownloadStoryEntity(singleStory: SingleStory): Boolean {
        return rowsToSuccess(
            downloadedStoryDAO.updateDownloadingStory(singleStory.toDownloadEntity())
        )
    }

    suspend fun saveDownloadedStory(singleStory: SingleStory) {
        downloadedStoryDAO.insert(singleStory.toDownloadEntity())
    }

    fun getAllDownloadStories(): Flow<Result<List<SingleStory>>> {
        return downloadedStoryDAO.getAllDownloadStories()
            .map { entities ->
                if (entities.isEmpty()) {
                    Result.Error(Error.EmptyResult)
                } else {
                    Result.Success(entities.map { it.toDomain() })
                }
            }
    }


    suspend fun isDownloadedStory(entityId: Long): Boolean {
        return downloadedStoryDAO.isDownloadedStory(entityId)
    }

    suspend fun getDownloadedStory(entityId: Long): DownloadStoryEntity? {
        return downloadedStoryDAO.getStory(entityId)
    }

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean {
        fileUtil.deleteFile(singleStory.audioFile)
        return rowsToSuccess(downloadedStoryDAO.delete(singleStory.entityId))
    }

    suspend fun getAllDownloadedEntityIds(): List<Long> {
        return downloadedStoryDAO.getAllDownloadCompleted().map { it.entityId }
    }

    suspend fun isStoryAllowedToDownload(): Boolean {
        return preferences.freeDownloadLimitCount > downloadedStoryDAO.getAllDownloadCompleted().size
    }

    fun getFreeDownloadLimitCount(): Int = preferences.freeDownloadLimitCount

    fun setFreeDownloadLimitCount(freeDownloadLimitCount: Int) {
        preferences.freeDownloadLimitCount = freeDownloadLimitCount
    }

}