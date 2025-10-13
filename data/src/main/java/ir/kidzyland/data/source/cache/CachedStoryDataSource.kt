package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.models.entity.StoryEntity
import javax.inject.Inject

class CachedStoryDataSource @Inject constructor(
    private val storyDAO: StoryDAO,
) {

    suspend fun removeStoriesByCategory(category: String) {
        storyDAO.removeStoriesByCategory(category)
    }

    suspend fun insertAllStories(storyEntities: List<StoryEntity>) {
        storyDAO.insertAll(storyEntities)
    }


}