package ir.kidzyland.data.source

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.models.Story
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource
) {

    /**
     * Get Stories list page by page
     * @param page page number
     */
    suspend fun getStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<Story>> {
        return remoteStoryDataSource.getStories(
            storyPreferences.isUserLoggedIn(),
            pageSize = pageSize,
            page = page,
            query = query,
            tags = tags
        )
    }


}