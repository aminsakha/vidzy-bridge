package ir.kidzyland.domain.repositories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.HomeTagTree
import ir.kidzyland.domain.models.story.SearchedStoryState
import ir.kidzyland.domain.models.story.Story
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {

    suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String
    ): Flow<PagingData<SearchedStoryState>>


    suspend fun getSingleStory(entityId: Long): Result<Story>

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem>

    suspend fun getSuggestedStories(storyId: Long): Result<List<Story>>

    suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>>

    suspend fun getBanners(): Result<List<Banner>>

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int,
    ): Flow<PagingData<Story>>

    fun getUserChangedSliderTimerCount(): Int

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>

}