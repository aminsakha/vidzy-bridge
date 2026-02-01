package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.*
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepository @Inject constructor(
    private val storyDataSource: StoryDataSource,
    private val storyPreferences: StoryPreferences
) :
    IStoryRepository {

    override suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String
    ): Flow<PagingData<SearchedStoryState>> {
        return storyDataSource.getSearchedStories(pageSize = pageSize, storyName).flow
    }

    override suspend fun getSingleStory(entityId: Long): Result<SingleStory> {
        return storyDataSource.getStory(entityId)
    }

    override suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> {
        return if (storyPreferences.isUserLoggedIn()) {
            storyDataSource.registerStoryHLS(entityId)
        } else {
            Result.Error(error = Error.NotLoggedIn)
        }
    }

    override suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStories(storyId)
    }

    override suspend fun sendListenTime(entityId: Long, listenTimeSeconds: Int): Result<Boolean> {
        return if (storyPreferences.isUserLoggedIn()) {
            storyDataSource.sendListenTime(entityId, listenTimeSeconds)
        } else {
            Result.Error(error = Error.NotLoggedIn)
        }
    }

    override suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>> {
        return storyDataSource.getAllStoryDynamicTagTree()
    }

    override suspend fun getBanners(): Result<List<Banner>> {
        return storyDataSource.getAllBanners()
    }

    override suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int
    ): Flow<PagingData<SingleStory>> {
        return storyDataSource.getAllProductsOfCategory(tagTreeCode, pageSize).flow
    }

    override fun getUserChangedSliderTimerCount(): Int {
        return storyDataSource.getUserChangedSliderTimerCount()
    }

    override suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return storyDataSource.rateStory(postId, rate)
    }
}
