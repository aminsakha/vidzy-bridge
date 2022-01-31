package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Story
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepository @Inject constructor(private val storyDataSource: StoryDataSource) :
    IStoryRepository {


    override suspend fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<Story>> =
        storyDataSource.getStories(page = page, pageSize = pageSize, query = query, tags = tags)

    override suspend fun getSingleStory(storyId: Int): Result<Story> {
        TODO("Not yet implemented")
    }

    override suspend fun favStory(storyId: Int): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getMyFavoriteStories(): Result<List<Story>> {
        TODO("Not yet implemented")
    }


}