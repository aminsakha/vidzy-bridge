package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {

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

    suspend fun getBanners(): Result<List<Banner>>

    fun getAllProductsOfCategory(
        tagTreeCode: Long,
        page: Int,
        pageSize: Int,
    ): Flow<Result<List<SingleStory>>>

    fun updateUserChangedSliderTimerCount(timerCount: Int?)

    fun getUserChangedSliderTimerCount(): Int

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>

}