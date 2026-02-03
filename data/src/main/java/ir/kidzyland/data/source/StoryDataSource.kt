package ir.kidzyland.data.source

import androidx.paging.Pager
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.*
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource
) {


    /**
     * Get searched stories
     * @param page page number
     */
    suspend fun getSearchedStories(
        pageSize: Int,
        name: String,
    ): Pager<Int, SearchedStoryState> {
        return remoteStoryDataSource.getSearchedStories(pageSize,name)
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

    suspend fun sendListenTime(entityId: Long, listenTimeSeconds: Int): Result<Boolean> =
        remoteStoryDataSource.sendListenTime(entityId, listenTimeSeconds)

    suspend fun getAllStoryDynamicTagTree(): Result<List<HomeTagTree>> =
        remoteStoryDataSource.getAllStoryDynamicTagTree()

    suspend fun getAllBanners(): Result<List<Banner>> {
        return remoteStoryDataSource.getAllBanners()
    }

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int,
    ): Pager<Int, SingleStory> {
        return remoteStoryDataSource.getAllProductsOfCategory(
            tagTreeCode,
            pageSize
        )
    }

    fun getUserChangedSliderTimerCount(): Int {
        return storyPreferences.userChangedSliderWaitingTimerCount
    }


    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return remoteStoryDataSource.rateStory(postId, rate)
    }


}
