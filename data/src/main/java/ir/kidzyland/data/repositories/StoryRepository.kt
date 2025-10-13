package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepository @Inject constructor(private val storyDataSource: StoryDataSource) :
    IStoryRepository {

    override suspend fun searchForStory(
        page: Int,
        pageSize: Int,
        storyName: String
    ): Result<List<SingleStory>> {
        return storyDataSource.searchForStory(page = page, pageSize = pageSize, storyName)
    }

    override suspend fun getSingleStory(entityId: Long): Result<SingleStory> {
        return storyDataSource.getStory(entityId)
    }

    override suspend fun registerStoryHLS(entityId: Long) =
        storyDataSource.registerStoryHLS(entityId)

    override suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStories(storyId)
    }

    override suspend fun getSuggestedStoriesForSearch(): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStoriesForSearch()
    }

    override suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<HomeTagTree>> {
        return storyDataSource.getAllStoryDynamicTagTree()
    }

    override fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllProducts(name, page, pageSize, tagTrees)
    }

    override suspend fun getBanners(): Result<List<Banner>> {
        return storyDataSource.getAllBanners()
    }

    override fun getAllProductsOfCategory(
        tagTreeCode: Long,
        page: Int,
        pageSize: Int
    ): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllProductsOfCategory(tagTreeCode, page, pageSize)
    }

    override fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        storyDataSource.updateUserChangedSliderTimerCount(timerCount)
    }

    override fun getUserChangedSliderTimerCount(): Int {
        return storyDataSource.getUserChangedSliderTimerCount()
    }

    override suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return storyDataSource.rateStory(postId, rate)
    }
}