package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SearchedStoryState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepository @Inject constructor(
    private val remoteStoryDataSource: RemoteStoryDataSource,
    private val storyPreferences: StoryPreferences
) :
    IStoryRepository {

    override suspend fun getSearchedStories(
        pageSize: Int,
        storyName: String
    ): Flow<PagingData<SearchedStoryState>> {
        return remoteStoryDataSource.getSearchedStories(pageSize = pageSize, storyName).flow
    }

    override suspend fun getSingleStory(entityId: Long): Result<SingleStory> {
        return remoteStoryDataSource.getStory(entityId)
    }

    override suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> {
        return if (storyPreferences.isUserLoggedIn()) {
            remoteStoryDataSource.registerStoryHLS(entityId)
        } else {
            Result.Error(error = Error.NotLoggedIn)
        }
    }

    override suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> {
        return remoteStoryDataSource.getSuggestedStories(storyId)
    }

    override suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>> {
        return remoteStoryDataSource.getAllStoryDynamicTagTree()
    }

    override suspend fun getBanners(): Result<List<Banner>> {
        return remoteStoryDataSource.getAllBanners()
    }

    override suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int
    ): Flow<PagingData<SingleStory>> {
        return remoteStoryDataSource.getAllProductsOfCategory(tagTreeCode, pageSize).flow
    }

    override fun getUserChangedSliderTimerCount(): Int {
        return storyPreferences.userChangedSliderWaitingTimerCount
    }

    override suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return remoteStoryDataSource.rateStory(postId, rate)
    }
}