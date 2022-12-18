package ir.kidzyland.data.source.cache

import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import javax.inject.Inject

class CachedStoryDataSource @Inject constructor(
    private val cacher: Cacher
) {

    suspend fun getHomePageStories(): Result<List<SingleStory>> {
        if (cacher.homeStoriesCacheExists()) {
            val items = cacher.getHomePageStories()
            items?.let {
                return Result.Success(it)
            }
        }
        return Result.Error(Error.NoCache)
    }

    suspend fun savePageHomeStories(homePageStories: List<SingleStory>) {
        cacher.saveHomePageStories(homePageStories)
    }


}