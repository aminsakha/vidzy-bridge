package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.models.response.banner.toDomain
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.source.paging.AllStoriesPagingSource
import ir.kidzyland.data.source.paging.SearchedStoriesPagingSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.HomeTagTree
import ir.kidzyland.domain.models.story.SearchedStoryState
import ir.kidzyland.domain.models.story.Story
import javax.inject.Inject

class RemoteStoryDataSource @Inject constructor(
    private val storyApiService: StoryApiService,
    private val tagTreeApiService: TagTreeApiService,
    private val bannerApiService: BannerApiService,
) {

    suspend fun getStory(
        entityId: Long,
    ): Result<Story> {

        return storyApiService.getSingleStory(entityId = entityId).mapEntityOrError(
            getOne = {
                val storyItem = it.singleResult
                storyItem?.customFields?.audioFile?.let { storyItem }
            },
            mapOne = {
                it.toDomain() },
        )
    }

    suspend fun registerStoryHLS(
        entityId: Long,
    ): Result<HLSItem> {
        return storyApiService.registerStoryHLS(entityId = entityId)
            .mapEntityOrError(
                getOne = {
                    val hLSItemResponse = it.singleResult
                    hLSItemResponse?.m3u8Link?.let {
                        hLSItemResponse
                    }
                },
                mapOne = { it.toDomain() }, nullError = Error.EmptyResult
            )
    }

    suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<Story>> {
        return storyApiService.getSuggestedStories(storyId)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
            )
    }

    /**
     * Search For stories
     */
    suspend fun getSearchedStories(pageSize: Int, name: String): Pager<Int, SearchedStoryState> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize, initialLoadSize = pageSize, enablePlaceholders = false
            ), pagingSourceFactory = {
                SearchedStoriesPagingSource(
                    storyName = name, api = storyApiService
                )
            })
    }

    suspend fun getAllStoryDynamicTagTree(): Result<List<HomeTagTree>> {
        return tagTreeApiService.getAllStoryDynamicTagTree().mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() },
        )
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        return bannerApiService.getAllBanners().mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() },
        )
    }

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int,
    ): Pager<Int, Story> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize, initialLoadSize = pageSize, enablePlaceholders = false
            ), pagingSourceFactory = {
                AllStoriesPagingSource(
                    tagTreeCode = tagTreeCode, api = storyApiService
                )
            })
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return storyApiService.rateStory(postId = postId, rate = rate).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { true },
            nullError = Error.EmptyResult,
        )
    }

}
