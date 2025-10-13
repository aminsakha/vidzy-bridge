package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.response.StoryItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.usecases.DownloadRepositoryUseCase
import javax.inject.Inject

class RemoteStoryDataSource @Inject constructor(
    private val storyApiService: StoryApiService,
    private val tagTreeApiService: TagTreeApiService,
    private val bannerApiService: BannerApiService,
    private val storyPreferences: StoryPreferences,
    private val cacher: Cacher,
    private val cachedStoryDataSource: CachedStoryDataSource,
    private val downloadRepositoryUseCase: DownloadRepositoryUseCase
) {


    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }


    /**
     * Get stories list page by page
     * @param page page number
     */

    suspend fun getStory(
        entityId: Long,
    ): Result<SingleStory> {
        return when (val response = getSingleStory(entityId)) {
            is NetworkResponse.Success -> {

                val storyItem = response.body.singleResult ?: return Result.Error(Error.NotFound)
                if (storyItem.customFields?.audioFile == null) return Result.Error(Error.NotFound)

                val downloadState =
                    downloadRepositoryUseCase.getDownloadedStory(storyItem.entityId)?.downloadState

                return Result.Success(storyItem.toDomain(downloadState = downloadState))

            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun registerStoryHLS(
        entityId: Long,
    ): Result<HLSItem> {
        return when (
            val response = storyApiService.registerStoryHLS(entityId)

        ) {
            is NetworkResponse.Success -> {

                val singleResult =
                    response.body.singleResult ?: return Result.Error(Error.EmptyResult)
                if (singleResult.m3u8Link == null) return Result.Error(Error.EmptyResult)

                return Result.Success(singleResult.toDomain())
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getErrorMessage()))

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getSuggestedStories(storyId)

        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getSuggestedStoriesForSearch(): Result<List<SingleStory>> {
        return when (val response = storyApiService.mostFavoritesStories(offset = 0, size = 50)) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun getStoriesResponseForSearch(
        page: Int,
        pageSize: Int,
        query: String? = null,
    ): GenericResponse<StoryItem> {
        return storyApiService.getAllProducts(
            offset = calculateOffsetFromPageNum(page, pageSize),
            pageSize = pageSize,
            name = query,
        )
    }


    /**
     * Search For stories
     */
    suspend fun searchForStory(page: Int, pageSize: Int, name: String): Result<List<SingleStory>> {
        return when (
            val response =
                getStoriesResponseForSearch(
                    page = page,
                    pageSize = pageSize,
                    query = name
                )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private suspend fun getSingleStory(
        entityId: Long,
    ): GenericResponse<StoryItem> {
        return storyApiService.getSingleStory(entityId)
    }

    suspend fun getAllStoryDynamicTagTree(): Result<List<HomeTagTree>> {
        return when (val response =
            tagTreeApiService.getAllStoryDynamicTagTree()) {
            is NetworkResponse.Success -> {
                val tagTrees = response.body.result
                tagTrees?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getAllProducts(
                name = name,
                offset = page,
                pageSize = pageSize,
                tagTrees = tagTrees
            )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories?.let { items ->
                    val mappedItems = items.map { it.toDomain() }
                    if (page == 1) {
                        tagTrees?.get(0)?.let { category ->
                            cachedStoryDataSource.removeStoriesByCategory(category)
                            cachedStoryDataSource.insertAllStories(
                                mappedItems.map {
                                    it.toEntity(
                                        category
                                    )
                                }
                            )
                        }
                    }
                    return Result.Success(mappedItems)
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        return when (val response = bannerApiService.getAllBanners()) {
            is NetworkResponse.Success -> {
                val banners = response.body.result
                banners?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        page: Int,
        pageSize: Int,
    ): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getAllProductsOfCategory(
                offset = calculateOffsetFromPageNum(page = page, pageSize = pageSize),
                pageSize = pageSize,
                id = tagTreeCode
            )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result ?: return Result.Error(Error.EmptyResult)
                if (stories.isEmpty()) return Result.Error(Error.EmptyResult)

                val downloadedEntityIds = downloadRepositoryUseCase.getAllDownloadedEntityIds()

                val mappedItems = stories.map {
                    it.toDomain(
                        calculateDownloadState(
                            it.entityId,
                            downloadedEntityIds
                        )
                    )
                }
                return Result.Success(mappedItems)

            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    private fun calculateDownloadState(
        entityId: Long,
        downloadedEntityIds: List<Long>
    ): DownloadState? {
        return if (downloadedEntityIds.contains(entityId)) DownloadState.DOWNLOAD_COMPLETED else null
    }


    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return when (val response = storyApiService.rateStory(postId, rate)) {
            is NetworkResponse.Success -> {
                response.body?.singleResult?.let {
                    Result.Success(true)
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

}