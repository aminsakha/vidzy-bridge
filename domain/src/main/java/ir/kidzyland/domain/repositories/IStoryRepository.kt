package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.HomeTagTree
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {

    /**
     * Token
     */
    fun getToken(): String?

    suspend fun refreshToken(): Result<String>

    suspend fun createUserStoryInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long
    ): Result<Unit>

    fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Flow<Result<List<SingleStory>>>


    suspend fun getHomePageStories(): Result<List<SingleStory>>

    suspend fun searchForStory(
        page: Int,
        pageSize: Int,
        storyName: String
    ): Result<List<SingleStory>>


    suspend fun getSingleStory(entityId: Long): Result<SingleStory>

    suspend fun getDownloadedStory(entityId: Long): SingleStory?

    suspend fun registerStory(entityId: Long): Result<StreamItem>

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem>

    suspend fun getSuggestedStories(storyId: Long): Result<List<SingleStory>>

    suspend fun getSuggestedStoriesForSearch(): Result<List<SingleStory>>

    suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>>

    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?
    ): Flow<Result<List<SingleStory>>>

    suspend fun getBanners(type: BannerType): Result<List<Banner>>

    fun getQueryStories(
        code: String, category: String
    ): Flow<Result<List<SingleStory>>>

    fun getAllCollectionAudioStories(
        collectionId: Long
    ): Flow<Result<List<SingleStory>>>

    fun getAllProductsOfCategory(
        categoryName: String,
        page: Int,
        pageSize: Int,
    ): Flow<Result<List<SingleStory>>>

    fun getAllCollections(
    ): Flow<Result<List<Collection>>>

    fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean

    fun updateAsPausedStory(singleStory: SingleStory): Boolean

    fun getAllDownloadedStories(): Flow<List<SingleStory>>

    fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean

    suspend fun isStoryExist(entityId: Long): Boolean

    suspend fun isDownloadedStory(entityId: Long): Boolean

    suspend fun saveDownloadingStory(singleStory: SingleStory)

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean

    suspend fun isStoryAllowedToDownload(): Boolean

    suspend fun checkStoryAllowedToDownload(): DownloadLicense

    suspend fun cleanDownloadData()

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?)

    fun getFreeDownloadLimitCount(): Int

    fun updateUserChangedSliderTimerCount(timerCount: Int?)

    fun getUserChangedSliderTimerCount(): Int

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>

    suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport>

    suspend fun downloadStoryFile(
        singleStory: SingleStory, downloadRange: Int,
        tryAgainCount: Int,
    ): Flow<Result<DownloadResponse>>

    fun getAllSubmittedStories(page: Int, pageSize: Int): Flow<Result<List<SingleStory>>>

    suspend fun getStoryDownloadState(entityId: Long): Result<DownloadState>
}