package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.RateStory
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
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
        storyDurationTime: Long,
    ): Result<Unit> {
        return storyDataSource.createUserGameInfo(
            entityId,
            storyName,
            startTimeSeconds,
            endTimeSeconds,
            storyDurationTime
        )
    }

    override fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?,
    ): Flow<Result<List<SingleStory>>> =
        storyDataSource.getAllStories(pageSize = pageSize, query = query)

    override suspend fun getHomePageStories(): Result<List<SingleStory>> {
        return storyDataSource.getHomePageStories()
    }

    override suspend fun searchForStory(page: Int, storyName: String): Result<List<SingleStory>> {
        return storyDataSource.searchForStory(page, storyName)
    }

    override suspend fun getSingleStory(entityId: Long): Result<SingleStory> {
        return storyDataSource.getStory(entityId)
    }

    override suspend fun getDownloadedStory(entityId: Long) =
        storyDataSource.getDownloadedStory(entityId)

    override suspend fun registerStory(entityId: Long): Result<StreamItem> {
        return storyDataSource.registerStory(entityId)
    }

    override suspend fun registerStoryHLS(entityId: Long) =
        storyDataSource.registerStoryHLS(entityId)

    override suspend fun getSuggestedStories(
        storyId: Int,
        isLoggedIn: Boolean,
    ): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStories(storyId, isLoggedIn)
    }

    override suspend fun getSuggestedStoriesForSearch(code: String?): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStoriesForSearch(code)
    }

    override suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>> {
        return storyDataSource.getAllStoryDynamicTagTree()
    }

    override fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllProducts(name, page, pageSize, tagTrees)
    }

    override suspend fun getBanners(type: BannerType): Result<List<Banner>> {
        return storyDataSource.getAllBanners(type)
    }

    override fun getQueryStories(code: String, category: String): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getQueryStories(code, category)
    }

    override fun getAllCollectionAudioStories(collectionId: Long): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllCollectionAudioStories(collectionId)
    }

    override fun getAllProductsOfCategory(categoryName: String): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllProductsOfCategory(categoryName)
    }

    override fun getAllSubmittedStories(
        page: Int,
        pageSize: Int,
    ): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllSubmittedStories(page, pageSize)
    }

    override fun getAllCollections(): Flow<Result<List<Collection>>> {
        return storyDataSource.getAllCollection()
    }

    override fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean {
        return storyDataSource.updateAsIsDownloadingStory(singleStory)
    }

    override fun updateAsPausedStory(singleStory: SingleStory): Boolean {
        return storyDataSource.updateAsPausedStory(singleStory)
    }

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

    override fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        storyDataSource.updateUserChangedSliderTimerCount(timerCount)
    }

    override fun getUserChangedSliderTimerCount(): Int {
        return storyDataSource.getUserChangedSliderTimerCount()
    }

    override suspend fun rateStory(storyBody: RateStory): Result<Boolean> {
        return storyDataSource.rateStory(storyBody)
    }

    override suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport> {
        return storyDataSource.getRatingReportByStoryId(storyId)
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

    override suspend fun downloadStoryFile(
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int
    ): Flow<Result<DownloadResponse>> {
        return storyDataSource.downloadStoryFile(singleStory, downloadRange, tryAgainCount)
    }
}