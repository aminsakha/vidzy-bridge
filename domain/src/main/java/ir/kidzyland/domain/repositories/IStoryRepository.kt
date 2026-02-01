package ir.kidzyland.domain.repositories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.*
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {

    suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String
    ): Flow<PagingData<SearchedStoryState>>


    suspend fun getSingleStory(entityId: Long): Result<SingleStory>

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem>

    suspend fun getSuggestedStories(storyId: Long): Result<List<SingleStory>>

    suspend fun sendListenTime(entityId: Long, listenTimeSeconds: Int): Result<Boolean>

    suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>>

    suspend fun getBanners(): Result<List<Banner>>

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int,
    ): Flow<PagingData<SingleStory>>

    fun getUserChangedSliderTimerCount(): Int

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>

}
