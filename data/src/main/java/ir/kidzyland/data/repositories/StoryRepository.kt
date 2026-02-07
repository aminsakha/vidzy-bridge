package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.SearchedStoryState
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepository @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource
) : BaseRepository, IStoryRepository {

    override suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String
    ): Flow<PagingData<SearchedStoryState>> {
        return remoteStoryDataSource.getSearchedStories(pageSize = pageSize, storyName).flow
    }

    override suspend fun getSingleStory(entityId: Long): Result<Story> {
        return remoteStoryDataSource.getStory(entityId)
    }

    override suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> {
        return requireLogin {
            remoteStoryDataSource.registerStoryHLS(entityId)
        }
    }

    override suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<Story>> {
        return remoteStoryDataSource.getSuggestedStories(storyId)
    }

    override suspend fun sendListenTime(entityId: Long, listenTimeSeconds: Int): Result<Boolean> {
        return if (storyPreferences.isUserLoggedIn()) {
            remoteStoryDataSource.sendListenTime(entityId, listenTimeSeconds)
        } else {
            Result.Error(error = Error.NotLoggedIn)
        }
    }

    override suspend fun getAllStoryCategories(limitedCategories: List<String>?): Result<List<Category>> {
        return remoteStoryDataSource.getAllStoryCategories()
    }

    override suspend fun getAllProductsOfCategory(
        categoryId: Long,
        pageSize: Int
    ): Flow<PagingData<Story>> {
        return remoteStoryDataSource.getAllProductsOfCategory(categoryId, pageSize).flow
    }

    override fun getUserChangedSliderTimerCount(): Int {
        return storyPreferences.userChangedSliderWaitingTimerCount
    }

    override suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return remoteStoryDataSource.rateStory(postId, rate)
    }
}
