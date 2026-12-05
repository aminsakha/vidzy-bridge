package ir.kidzyland.domain.repositories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.CategoryDetails
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.InteractiveStory
import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.models.story.StoryCharacter
import kotlinx.coroutines.flow.Flow

interface IStoryRepository {

    suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String,
    ): Flow<PagingData<Story>>

    suspend fun getMostFavoriteStories(offset: Int, size: Int): Result<List<Story>>

    suspend fun getSingleStory(entityId: Long): Result<Story>

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem>

    suspend fun getSuggestedStories(storyId: Long): Result<List<Story>>

    suspend fun sendListenProgress(
        entityId: Long,
        listenDurationSeconds: Int,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ): Result<Boolean>

    suspend fun getLastListened(): Result<List<LastListenedStory>>

    suspend fun sendDownloaded(entityId: Long): Result<Boolean>

    suspend fun getAllStoryCategories(limitedCategories: List<String>?): Result<List<Category>>

    suspend fun getCharacters(): Result<List<StoryCharacter>>

    suspend fun getInteractiveStories(): Result<List<InteractiveStory>>

    suspend fun sendInteractiveStoryProgress(
        entityId: Long,
        interactDurationSeconds: Int,
    ): Result<Boolean>

    suspend fun getCategoryById(categoryId: Long): Result<CategoryDetails>

    suspend fun getAllProductsOfCategory(
        categoryId: Long,
        pageSize: Int,
    ): Flow<PagingData<CategoryStory>>

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean>

    suspend fun getProductsByCharacter(
        characterId: Long,
        pageSize: Int,
    ): Flow<PagingData<CategoryStory>>
}
