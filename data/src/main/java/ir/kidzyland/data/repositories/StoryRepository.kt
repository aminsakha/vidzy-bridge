package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.repositories.IStoryRepository
import ir.kidzyland.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

class StoryRepository @Inject constructor(private val storyDataSource: StoryDataSource) :
    IStoryRepository {

    override fun getToken(): String? {
        return storyDataSource.getToken()
    }

    override suspend fun refreshToken(): Result<String> {
        return storyDataSource.refreshToken()
    }

    override suspend fun createUserStoryInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long
    ): Result<Unit> {
        return storyDataSource.createUserGameInfo(
            entityId,
            storyName,
            startTimeSeconds,
            endTimeSeconds,
            storyDurationTime
        )
    }

    override suspend fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<SingleStory>> =
        storyDataSource.getStories(page = page, pageSize = pageSize, query = query, tags = tags)

    override suspend fun getHomePageStories(): Result<List<SingleStory>> {
        return storyDataSource.getHomePageStories()
    }

    override suspend fun searchForStory(page: Int, storyName: String): Result<List<SingleStory>> {
        return storyDataSource.searchForStory(page, storyName)
    }

    override suspend fun getSingleStory(entityId: Long): Result<SingleStory> {
        return storyDataSource.getStory(entityId)
    }

    override suspend fun registerStory(entityId: Long): Result<StreamItem> {
        return storyDataSource.registerStory(entityId)
    }

    override suspend fun getSuggestedStories(): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStories()
    }

    override fun canPlayStory(): Boolean {
        return storyDataSource.canPlayStory()
    }

    override suspend fun getAllStoryDynamicTagTree(): Result<List<TagTree>> {
        return storyDataSource.getAllStoryDynamicTagTree()
    }

    override fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tags: List<String>?,
        tagTrees: List<String>?
    ): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllProducts(name, page, pageSize, tags, tagTrees)
    }

    override suspend fun getSliders(): Result<List<Banner>> {
        return storyDataSource.getAllBanners()
    }

    override fun getQueryStories(code: String, category: String): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getQueryStories(code, category)
    }

    override fun getAllCollectionAudioStories(collectionId: Long): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllCollectionAudioStories(collectionId)
    }

    override fun getAllCollections(): Flow<Result<List<Collection>>> {
        return storyDataSource.getAllCollection()
    }

    override fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean {
        return storyDataSource.updateAsIsDownloadingStory(singleStory)
    }

//    override fun updateDownloadStoryAsDownloaded(singleStory: SingleStory): Boolean {
//        return storyDataSource.updateDownloadStoryAsDownloaded(singleStory)
//    }
//
//    override fun updateAsPausedStory(singleStory: SingleStory): Boolean {
//        return storyDataSource.updateAsPausedStory(singleStory)
//    }
//
//    override fun getNextDownloadingStory(): SingleStory? {
//        return storyDataSource.getNextDownloadingStory()
//    }

    override fun getAllDownloadedStories(): Flow<List<SingleStory>> {
        return storyDataSource.getAllDownloadedStories()
    }

    override fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
        return storyDataSource.updateStoryDownloadedBytes(entityId, downloadedBytes)
    }

    override fun isStoryExist(entityId: Long): Boolean {
        return storyDataSource.isStoryExist(entityId)
    }

    override suspend fun isStoryAllowedToDownload(): Boolean {
        return storyDataSource.isStoryAllowedToDownload()
    }

    override suspend fun checkStoryAllowedToDownload(): DownloadLicense {
        return storyDataSource.checkStoryAllowedToDownload()
    }

    override fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        storyDataSource.updateDownloadLimitCount(freeDownloadLimitCount)
    }

    override fun getFreeDownloadLimitCount(): Int {
        return storyDataSource.getFreeDownloadLimitCount()
    }

    override suspend fun cleanDownloadData() {
        storyDataSource.cleanDownloadData()
    }

    override suspend fun saveDownloadingStory(singleStory: SingleStory) {
        storyDataSource.saveDownloadingStory(singleStory)
    }

    override suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean {
        return storyDataSource.deleteDownloadedStory(singleStory)
    }

//    override suspend fun getNewChunk(url: String, range: String): Result<ByteArray> {
//        return storyDataSource.getNewChunk(url, range)
//    }

    override fun downloadStoryFile(
        file: File,
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int,
        downloadListener: DownloadListener
    ) {
        storyDataSource.downloadStoryFile(
            file,
            singleStory,
            downloadRange,
            tryAgainCount,
            downloadListener
        )
    }


//Flow

//    override suspend fun downloadStoryFile(
//        file: File,
//        singleStory: SingleStory,
//        downloadRange: Int,
//        tryAgainCount: Int
//    ) : Flow<Result<List<DownloadResponse>>> {
//       return storyDataSource.downloadStoryFile(file, singleStory, downloadRange, tryAgainCount)
//    }
}