package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.BaseDataSource
import ir.kidzyland.data.source.paging.AllStoriesPagingSource
import ir.kidzyland.data.source.paging.SearchedStoriesPagingSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SearchedStoryState
import ir.kidzyland.domain.models.SingleStory
import javax.inject.Inject

class RemoteStoryDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val storyApiService: StoryApiService,
    private val tagTreeApiService: TagTreeApiService,
    private val bannerApiService: BannerApiService,
) : BaseDataSource {

    suspend fun getStory(
        entityId: Long,
    ): Result<SingleStory> {

        return storyApiService.getSingleStory(entityId = entityId).mapEntityOrError(
            onSuccess = {
                val storyItem = it.singleResult
                storyItem?.customFields?.audioFile?.let { storyItem }
            },
            toDomain = { it.toDomain() },
        )
    }

    suspend fun registerStoryHLS(
        entityId: Long,
    ): Result<HLSItem> {
        return storyApiService.registerStoryHLS(entityId = entityId)
            .mapEntityOrError(
                onSuccess = {
                    val hLSItemResponse = it.singleResult
                    hLSItemResponse?.m3u8Link?.let {
                        hLSItemResponse
                    }
                },
                toDomain = { it.toDomain() }, defaultError = Error.EmptyResult
            )
    }

    suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> {
        return storyApiService.getSuggestedStories(storyId)
            .mapEntitiesOrError(
                onSuccess = { it.result },
                toDomain = { it.toDomain() },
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
            onSuccess = { it.result },
            toDomain = { it.toDomain() },
        )
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        return bannerApiService.getAllBanners().mapEntitiesOrError(
            onSuccess = { it.result },
            toDomain = { it.toDomain() },
        )
    }

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int,
    ): Pager<Int, SingleStory> {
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
            onSuccess = { it.singleResult },
            toDomain = { true },
            defaultError = Error.EmptyResult,
        )
    }

}
