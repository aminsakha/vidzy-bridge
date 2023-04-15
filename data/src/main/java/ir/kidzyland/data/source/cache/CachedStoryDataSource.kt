package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import javax.inject.Inject

class CachedStoryDataSource @Inject constructor(
    private val cacher: Cacher,
    private val storyDAO: StoryDAO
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

    suspend fun getAllProducts(category: String): Result<List<SingleStory>> {
        val stories = storyDAO.getAllByCategory(category)?.reversed()
        stories?.let { items ->
            if (stories.isNullOrEmpty()) {
                return Result.Error(Error.NoCache)
            }
            return Result.Success(items.map { it.toDomain() })
        } ?: kotlin.run {
            return Result.Error(Error.NoCache)
        }
    }

    suspend fun removeAllStories() {
        storyDAO.removeAll()
    }

    suspend fun removeStoriesByCategory(category: String) {
        storyDAO.removeStoriesByCategory(category)
    }

    suspend fun insertAllStories(storyEntities: List<StoryEntity>) {
        storyDAO.insertAll(storyEntities)
    }
}