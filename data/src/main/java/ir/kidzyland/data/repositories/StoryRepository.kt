package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepository @Inject constructor(private val storyDataSource: StoryDataSource) :
    IStoryRepository {

    override fun getToken(): String? {
        return storyDataSource.getToken()
    }

    override suspend fun refreshToken(): Result<String> {
        return storyDataSource.refreshToken()
    }

    override suspend fun createUserStoryInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long
    ): Result<Unit> {
        return storyDataSource.createUserGameInfo(
            entityId,
            storyName,
            startTimeSeconds,
            endTimeSeconds,
            storyDurationTime
        )
    }

    override suspend fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<SingleStory>> =
        storyDataSource.getStories(page = page, pageSize = pageSize, query = query, tags = tags)

    override suspend fun getHomePageStories(): Result<List<SingleStory>> {
        return storyDataSource.getHomePageStories()
    }

    override suspend fun searchForStory(page: Int, storyName: String): Result<List<SingleStory>> {
        return storyDataSource.searchForStory(page, storyName)
    }

    override suspend fun getSingleStory(entityId: Long): Result<SingleStory> {
        return storyDataSource.getStory(entityId)
    }

    override suspend fun registerStory(entityId: Long): Result<StreamItem> {
        return storyDataSource.registerStory(entityId)
    }

    override suspend fun getSuggestedStories(): Result<List<SingleStory>> {
        return storyDataSource.getSuggestedStories()
    }

    override fun canPlayStory(): Boolean {
        return storyDataSource.canPlayStory()
    }

    override suspend fun getAllStoryDynamicTagTree(): Result<List<TagTree>> {
        return storyDataSource.getAllStoryDynamicTagTree()
    }

    override fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tags: List<String>?,
        tagTrees: List<String>?
    ): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllProducts(name, page, pageSize, tags, tagTrees)
    }

    override suspend fun getSliders(): Result<List<Banner>> {
        return storyDataSource.getAllBanners()
    }

    override fun getQueryStories(code: String, category: String): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getQueryStories(code, category)
    }

    override fun getAllCollectionAudioStories(collectionId: Long): Flow<Result<List<SingleStory>>> {
        return storyDataSource.getAllCollectionAudioStories(collectionId)
    }

    override fun getAllCollections(): Flow<Result<List<Collection>>> {
        return storyDataSource.getAllCollection()
    }
}