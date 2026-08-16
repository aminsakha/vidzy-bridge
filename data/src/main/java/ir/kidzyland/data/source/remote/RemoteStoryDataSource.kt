package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.source.paging.AllStoriesPagingSource
import ir.kidzyland.data.source.paging.SearchedStoriesPagingSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.toLoadResult
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.SearchedStoryState
import ir.kidzyland.domain.models.story.Story
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteStoryDataSource @Inject constructor(private val storyApiService: StoryApiService) {

    suspend fun getStory(entityId: Long): Result<Story> {

        return storyApiService
            .getSingleStory(entityId = entityId)
            .mapEntityOrError(
                getOne = {
                    val storyItem = it.singleResult
                    storyItem?.customFields?.audioFile?.let { storyItem }
                },
                mapOne = { it.toDomain() },
            )
    }

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> {
        return storyApiService
            .registerStoryHLS(entityId = entityId)
            .mapEntityOrError(
                getOne = {
                    val hLSItemResponse = it.singleResult
                    hLSItemResponse?.m3u8Link?.let { hLSItemResponse }
                },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult,
            )
    }

    suspend fun getSuggestedStories(storyId: Long): Result<List<Story>> {
        return storyApiService
            .getSuggestedStories(storyId)
            .mapEntitiesOrError(getList = { it.result }, mapItem = { it.toDomain() })
    }

    /** Search For stories */
    suspend fun getSearchedStories(pageSize: Int, name: String): Pager<Int, SearchedStoryState> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                SearchedStoriesPagingSource(storyName = name, api = storyApiService)
            },
        )
    }

    suspend fun getAllStoryCategories(): Result<List<Category>> {
        return storyApiService
            .getAllStoryCategories()
            .mapEntitiesOrError(getList = { it.result }, mapItem = { it.toDomain() })
    }

    fun getAllProductsOfCategory(categoryId: Long, pageSize: Int): Pager<Int, Story> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                AllStoriesPagingSource(
                    loadResult = { offset, pageSize, currentPage ->
                        storyApiService
                            .getAllProductsOfCategory(
                                id = categoryId,
                                offset = offset,
                                pageSize = pageSize,
                            )
                            .toLoadResult(currentPage, pageSize = pageSize) { response ->
                                response.result?.map { it.toDomain() } ?: emptyList()
                            }
                    }
                )
            },
        )
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return storyApiService
            .rateStory(postId = postId, rate = rate)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { true },
                nullError = Error.EmptyResult,
            )
    }

    suspend fun sendListenProgress(
        entityId: Long,
        listenDurationSeconds: Int,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ): Result<Boolean> {
        return storyApiService
            .sendListenProgress(
                entityId = entityId,
                listenDurationSeconds = listenDurationSeconds,
                playbackPositionSeconds = playbackPositionSeconds,
                totalDurationSeconds = totalDurationSeconds,
            )
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { true },
                nullError = Error.Unknown,
            )
    }

    suspend fun sendDownloaded(entityId: Long): Result<Boolean> {
        return storyApiService
            .sendDownloaded(entityId = entityId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { true },
                nullError = Error.Unknown,
            )
    }
}
