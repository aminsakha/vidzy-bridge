package ir.kidzyland.data.source

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource,
    private val cachedStoryDataSource: CachedStoryDataSource) {


    /**
     * Get searched stories
     * @param page page number
     */
    suspend fun searchForStory(
        page: Int,
        pageSize: Int,
        name: String,
    ): Result<List<SingleStory>> {
        return when (val result = remoteStoryDataSource.searchForStory(page, pageSize, name)) {
            is Result.Success -> {
                result
            }

            is Result.Error -> result
        }
    }

    suspend fun getStory(entityId: Long): Result<SingleStory> {
        return when (
            val result = remoteStoryDataSource.getStory(
                entityId
            )
        ) {
            is Result.Success -> {
                result
            }

            is Result.Error -> result
        }
    }

    suspend fun registerStoryHLS(entityId: Long) =
        remoteStoryDataSource.registerStoryHLS(entityId)

    suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> =
        remoteStoryDataSource.getSuggestedStories(storyId)

    suspend fun getSuggestedStoriesForSearch(): Result<List<SingleStory>> =
        remoteStoryDataSource.getSuggestedStoriesForSearch()

    suspend fun getAllStoryDynamicTagTree(): Result<List<HomeTagTree>> =
        remoteStoryDataSource.getAllStoryDynamicTagTree()


    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            emit(
                when (
                    val result = remoteStoryDataSource.getAllProducts(
                        name,
                        page,
                        pageSize,
                        tagTrees
                    )
                ) {
                    is Result.Success -> {
                        result
                    }

                    else ->
                        result
                }
            )
        }
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        return remoteStoryDataSource.getAllBanners()
    }

    fun getAllProductsOfCategory(
        tagTreeCode: Long,
        page: Int,
        pageSize: Int,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            when (
                val result = remoteStoryDataSource.getAllProductsOfCategory(
                    tagTreeCode,
                    page, pageSize
                )
            ) {
                is Result.Success -> {
                    emit(result)
                }

                is Result.Error -> {
                    emit(result)
                }
            }
        }
    }

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        if (timerCount != null) {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }

    fun getUserChangedSliderTimerCount(): Int {
        return storyPreferences.userChangedSliderWaitingTimerCount
    }


    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return remoteStoryDataSource.rateStory(postId, rate)
    }


}
