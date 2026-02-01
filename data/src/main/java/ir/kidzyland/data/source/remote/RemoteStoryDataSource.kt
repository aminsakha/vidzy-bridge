package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.*
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.response.StoryItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.source.paging.AllStoriesPagingSource
import ir.kidzyland.data.source.paging.SearchedStoriesPagingSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.*
import javax.inject.Inject

class RemoteStoryDataSource @Inject constructor(
    private val storyApiService: StoryApiService,
    private val tagTreeApiService: TagTreeApiService,
    private val bannerApiService: BannerApiService,
) {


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


                return Result.Success(storyItem.toDomain())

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

            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)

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

    /**
     * Search For stories
     */
    suspend fun getSearchedStories(pageSize: Int, name: String): Pager<Int, SearchedStoryState> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                SearchedStoriesPagingSource(
                    storyName = name,
                    api = storyApiService
                )
            }
        )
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
        pageSize: Int,
    ): Pager<Int, SingleStory> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                AllStoriesPagingSource(
                    tagTreeCode = tagTreeCode,
                    api = storyApiService
                )
            }
        )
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

    suspend fun sendListenTime(entityId: Long, listenTimeSeconds: Int): Result<Boolean> {
        return when (val response = storyApiService.sendListenTime(entityId, listenTimeSeconds)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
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
