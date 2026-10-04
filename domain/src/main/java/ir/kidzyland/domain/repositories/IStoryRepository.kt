package ir.kidzyland.domain.repositories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.SearchedStoryState
import ir.kidzyland.domain.models.story.Story
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {

    suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String,
    ): Flow<PagingData<SearchedStoryState>>

    suspend fun getSingleStory(entityId: Long): Result<Story>

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem>

    suspend fun getSuggestedStories(storyId: Long): Result<List<Story>>

    suspend fun sendListenProgress(
        entityId: Long,
        listenDurationSeconds: Int,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ): Result<Boolean>

    suspend fun sendDownloaded(entityId: Long): Result<Boolean>

    suspend fun getAllStoryCategories(limitedCategories: List<String>?): Result<List<Category>>

    suspend fun getAllProductsOfCategory(categoryId: Long, pageSize: Int): Flow<PagingData<Story>>

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>
}
