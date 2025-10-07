package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {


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

    fun updateUserChangedSliderTimerCount(timerCount: Int?)

    fun getUserChangedSliderTimerCount(): Int

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>

    suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport>

    fun getAllSubmittedStories(page: Int, pageSize: Int): Flow<Result<List<SingleStory>>>

}