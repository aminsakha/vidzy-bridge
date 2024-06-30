package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.DownloadStoryDAO
import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toDownloadEntity
import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.data.util.FileUtil
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.toInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CachedStoryDataSource @Inject constructor(
    private val cacher: Cacher,
    private val storyDAO: StoryDAO,
    private val downloadedStoryDAO: DownloadStoryDAO,
    private val fileUtil: FileUtil
) {

    suspend fun getHomePageStories(): Result<List<SingleStory>> {
        if (cacher.homeStoriesCacheExists()) {
            val items = cacher.getHomePageStories()
            items?.let {
                return Result.Success(it)
            }
        }
        return Result.Error(Error.NoCache)
    }

    fun checkItemsIsDownloaded(
        stories: List<SingleStory>?,
        downloadedIds: List<Long>
    ): List<SingleStory>? {
        stories?.forEach {
            if (downloadedIds.contains(it.entityId))
                it.downloadState = DownloadState.DOWNLOAD_COMPLETED
        }
        return stories
    }

    suspend fun savePageHomeStories(homePageStories: List<SingleStory>) {
        cacher.saveHomePageStories(homePageStories)
    }

    suspend fun getAllProducts(category: String): Result<List<SingleStory>> {
        val stories = storyDAO.getAllByCategory(category)?.reversed()
        stories?.let { items ->
            if (stories.isNullOrEmpty()) {
                return Result.Error(Error.NoCache)
            }
            return Result.Success(items.map { it.toDomain() })
        } ?: kotlin.run {
            return Result.Error(Error.NoCache)
        }
    }

    suspend fun removeAllStories() {
        storyDAO.removeAll()
    }

    suspend fun removeStoriesByCategory(category: String) {
        storyDAO.removeStoriesByCategory(category)
    }

    suspend fun insertAllStories(storyEntities: List<StoryEntity>) {
        storyDAO.insertAll(storyEntities)
    }

    fun updateDownloadStoryAsDownloaded(
        entityId: Long,
        downloadedBytes: Long,
        downloadState: Int
    ): Boolean {
        return downloadedStoryDAO.updateDownloadStoryAsDownloaded(
            entityId,
            downloadedBytes,
            downloadState
        ) > -1
    }

    fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean {
        return downloadedStoryDAO.updateAsIsDownloadingStory(singleStory.entityId,singleStory.downloadedBytes) > -1
    }

    fun updateDownloadStoryEntity(singleStory: SingleStory): Boolean {
        return downloadedStoryDAO.updateDownloadingStory(singleStory.toDownloadEntity()) > -1
    }

    fun updateAsPausedStory(entityId: Long, downloadedBytes: Long): Boolean {
        return downloadedStoryDAO.updateAsPausedStory(entityId, downloadedBytes) > -1
    }

    fun getNextDownloadingStory(): DownloadStoryEntity? {
        return downloadedStoryDAO.getNextDownloadingStory()
    }

    fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
        return downloadedStoryDAO.updateStoryDownloadedBytes(entityId, downloadedBytes) > -1
    }

    suspend fun saveDownloadedStory(singleStory: SingleStory) {
        return downloadedStoryDAO.insert(singleStory.toDownloadEntity())
    }

    fun isStoryExist(entityId: Long): Boolean {
        return downloadedStoryDAO.isStoryExist(entityId)
    }

    suspend fun getDownloadedStory(entityId: Long): DownloadStoryEntity {
        return downloadedStoryDAO.getStory(entityId)
    }

    fun getAllDownloadedStories(): Flow<List<SingleStory>> {
        return downloadedStoryDAO.getAllDownloadedStories().map { list ->
            list!!.map {
                it.toDomain()
            }
        }
    }

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean {
        fileUtil.deleteFile(singleStory.audioFile)
        fileUtil.deleteFile(singleStory.audioTitle)
        return downloadedStoryDAO.delete(singleStory.entityId) > -1
    }

    suspend fun getAllDownloadedEntityIds(): List<Long> {
        return downloadedStoryDAO.getAllDownloadCompleted().map {
            it.entityId
        }
    }

    suspend fun isStoryAllowedToDownload(allowedCount: Int): Boolean {
        return allowedCount > downloadedStoryDAO.getAllDownloadCompleted().size
    }

    suspend fun cleanDownloadData() {
        val stories = downloadedStoryDAO.getAll()

        for (story in stories) {
            if (story.downloadState != DownloadState.DOWNLOAD_COMPLETED.toInt()) {
                deleteDownloadedStory(story.toDomain())
            }
        }
    }
}