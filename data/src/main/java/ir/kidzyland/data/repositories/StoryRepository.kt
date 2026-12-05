package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.CategoryDetails
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.InteractiveStory
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.models.story.StoryCharacter
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepository
@Inject
constructor(
    override val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource,
) : BaseRepository, IStoryRepository {

    override suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String,
    ): Flow<PagingData<Story>> {
        return remoteStoryDataSource.getSearchedStories(pageSize = pageSize, storyName).flow
    }

    override suspend fun getMostFavoriteStories(offset: Int, size: Int): Result<List<Story>> =
        remoteStoryDataSource.getMostFavoriteStories(offset, size)

    override suspend fun getSingleStory(entityId: Long): Result<Story> {
        return remoteStoryDataSource.getStory(entityId)
    }

    override suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> {
        return requireLogin { remoteStoryDataSource.registerStoryHLS(entityId) }
    }

    override suspend fun getSuggestedStories(storyId: Long): Result<List<Story>> {
        return remoteStoryDataSource.getSuggestedStories(storyId)
    }

    override suspend fun sendListenProgress(
        entityId: Long,
        listenDurationSeconds: Int,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ): Result<Boolean> {
        return requireLogin {
            remoteStoryDataSource.sendListenProgress(
                entityId = entityId,
                listenDurationSeconds = listenDurationSeconds,
                playbackPositionSeconds = playbackPositionSeconds,
                totalDurationSeconds = totalDurationSeconds,
            )
        }
    }

    override suspend fun getLastListened() = requireLogin { remoteStoryDataSource.getLastListened() }

    override suspend fun sendDownloaded(entityId: Long): Result<Boolean> {
        return requireLogin { remoteStoryDataSource.sendDownloaded(entityId) }
    }

    override suspend fun getAllStoryCategories(
        limitedCategories: List<String>?,
    ): Result<List<Category>> {
        return remoteStoryDataSource.getAllStoryCategories()
    }

    override suspend fun getCharacters(): Result<List<StoryCharacter>> =
        remoteStoryDataSource.getCharacters()

    override suspend fun getInteractiveStories(): Result<List<InteractiveStory>> =
        remoteStoryDataSource.getInteractiveStories()

    override suspend fun sendInteractiveStoryProgress(
        entityId: Long,
        interactDurationSeconds: Int,
    ): Result<Boolean> = requireLogin {
        remoteStoryDataSource.sendInteractiveStoryProgress(
            entityId = entityId,
            interactDurationSeconds = interactDurationSeconds,
        )
    }

    override suspend fun getCategoryById(categoryId: Long): Result<CategoryDetails> {
        return remoteStoryDataSource.getCategoryById(categoryId)
    }

    override suspend fun getAllProductsOfCategory(
        categoryId: Long,
        pageSize: Int,
    ): Flow<PagingData<CategoryStory>> {
        return remoteStoryDataSource.getAllProductsOfCategory(categoryId, pageSize).flow
    }

    override suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return remoteStoryDataSource.rateStory(postId, rate)
    }

    override suspend fun getProductsByCharacter(
        characterId: Long,
        pageSize: Int,
    ): Flow<PagingData<CategoryStory>> =
        remoteStoryDataSource.getProductsByCharacter(characterId, pageSize).flow
}
