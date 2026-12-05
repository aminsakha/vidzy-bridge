package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.models.body.InteractiveStoryProgressBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.story.CategoryStoryDto
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.models.response.story.toSuggestedStoryDomain
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.source.paging.OffsetPagingSource
import ir.kidzyland.data.source.paging.SearchedStoriesPagingSource
import ir.kidzyland.data.util.mapEntitiesAllowEmpty
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.CategoryDetails
import ir.kidzyland.domain.models.story.CategoryStory
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.models.story.InteractiveStory
import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.models.story.StoryCharacter
import java.net.HttpURLConnection
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteStoryDataSource @Inject constructor(private val storyApiService: StoryApiService) {

    private val cachedMostFavoriteStories = ConcurrentHashMap<Pair<Int, Int>, List<Story>>()
    private var cachedCategories: List<Category>? = null
    private var cachedCharacters: List<StoryCharacter>? = null

    suspend fun getStory(entityId: Long): Result<Story> {

        return storyApiService
            .getSingleStory(entityId = entityId)
            .mapEntityOrError(
                getOne = {
                    val storyItem = it.singleResult
                    storyItem?.customFields?.audioFile?.let { storyItem }
                },
                mapOne = { it.toDomain(RuntimeConfig.env.imageBaseUrl) },
            )
    }

    suspend fun registerStoryHLS(entityId: Long): Result<HLSItem> {
        return storyApiService
            .registerStoryHLS(entityId = entityId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult,
            )
    }

    suspend fun getSuggestedStories(storyId: Long): Result<List<Story>> {
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return storyApiService
            .getSuggestedStories(storyId)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toSuggestedStoryDomain(imageBaseUrl) },
            )
    }

    /** Search For stories */
    suspend fun getSearchedStories(pageSize: Int, name: String): Pager<Int, Story> {
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                SearchedStoriesPagingSource(
                    storyName = name,
                    imageBaseUrl = imageBaseUrl,
                    api = storyApiService,
                )
            },
        )
    }

    suspend fun getAllStoryCategories(): Result<List<Category>> {
        cachedCategories?.let { return Result.Success(it) }
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return storyApiService
            .getAllStoryCategories()
            .mapEntitiesAllowEmpty(
                getList = { it.result },
                mapItem = { it.toDomain(imageBaseUrl) },
            )
            .also { result ->
                if (result is Result.Success) cachedCategories = result.data
            }
    }

    suspend fun getMostFavoriteStories(offset: Int, size: Int): Result<List<Story>> {
        val cacheKey = offset to size
        cachedMostFavoriteStories[cacheKey]?.let { return Result.Success(it) }
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        val response = storyApiService.mostFavoritesStories(offset = offset, size = size)
        return response.mapEntitiesAllowEmpty(
            getList = { it.result },
            mapItem = { it.toSuggestedStoryDomain(imageBaseUrl) },
        ).also { result ->
            if (result is Result.Success) cachedMostFavoriteStories[cacheKey] = result.data
        }
    }

    suspend fun getCharacters(): Result<List<StoryCharacter>> {
        cachedCharacters?.let { return Result.Success(it) }
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return when (val response = storyApiService.getCharacters()) {
            is NetworkResponse.Success -> {
                if (response.body.hasError) {
                    Result.Error(Error.ServerError(response.body.message))
                } else {
                    val characters = response.body.result.orEmpty().map { it.toDomain(imageBaseUrl) }
                    if (characters.any { it == null }) Result.Error(Error.Unknown)
                    else Result.Success(characters.filterNotNull())
                }
            }
            NetworkResponse.SuccessWithOutBody -> Result.Error(Error.EmptyResult)
            is NetworkResponse.ApiError -> when (response.code) {
                HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                else -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            is NetworkResponse.UnknownError -> Result.Error(Error.Unknown)
        }.also { result ->
            if (result is Result.Success) cachedCharacters = result.data
        }
    }

    suspend fun getInteractiveStories(): Result<List<InteractiveStory>> {
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        val response = storyApiService.getInteractiveStories()
        if (response is NetworkResponse.Success && response.body.hasError) {
            return Result.Error(Error.ServerError(response.body.message))
        }
        return response.mapEntitiesAllowEmpty(
            getList = { it.result },
            mapItem = { it.toDomain(imageBaseUrl) },
        )
    }

    suspend fun getCategoryById(categoryId: Long): Result<CategoryDetails> =
        when (val response = storyApiService.getCategoryById(categoryId)) {
            is NetworkResponse.Success -> {
                when {
                    response.body.hasError ->
                        Result.Error(Error.ServerError(response.body.message))

                    else ->
                        response.body.toDomain()?.let { category -> Result.Success(category) }
                            ?: Result.Error(Error.NotFound)
                }
            }

            NetworkResponse.SuccessWithOutBody -> Result.Error(Error.NotFound)
            is NetworkResponse.ApiError ->
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
                }

            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            is NetworkResponse.UnknownError -> Result.Error(Error.Unknown)
        }

    fun getAllProductsOfCategory(categoryId: Long, pageSize: Int): Pager<Int, CategoryStory> {
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    prefetchDistance = 2,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                OffsetPagingSource(
                    loadPage = { offset, pageSize ->
                        storyApiService
                            .getAllProductsOfCategory(
                                id = categoryId,
                                offset = offset,
                                pageSize = pageSize,
                            )
                            .mapEntitiesAllowEmpty(
                                getList = { response -> response.result },
                                mapItem = { story: CategoryStoryDto ->
                                    story.toDomain(imageBaseUrl)
                                },
                            )
                    }
                )
            },
        )
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        val response = storyApiService.rateStory(postId = postId, rate = rate)
        if (response is NetworkResponse.Success && response.body.hasError) {
            return Result.Error(Error.ServerError(response.body.message.orEmpty()))
        }
        return response
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { true },
                nullError = Error.EmptyResult,
            )
    }

    fun getProductsByCharacter(characterId: Long, pageSize: Int): Pager<Int, CategoryStory> {
        val imageBaseUrl = RuntimeConfig.env.imageBaseUrl
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                prefetchDistance = 2,
                initialLoadSize = pageSize,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = {
                OffsetPagingSource(
                    loadPage = { offset, size ->
                        val response = storyApiService.getProductsByCharacter(
                            offset = offset.toString(),
                            size = size.toString(),
                            characterEntityId = characterId,
                        )
                        if (response is NetworkResponse.Success && response.body.hasError) {
                            Result.Error(Error.ServerError(response.body.message.orEmpty()))
                        } else {
                            response.mapEntitiesAllowEmpty(
                                getList = { it.result },
                                mapItem = { story: CategoryStoryDto -> story.toDomain(imageBaseUrl) },
                            )
                        }
                    },
                )
            },
        )
    }

    suspend fun sendListenProgress(
        entityId: Long,
        listenDurationSeconds: Int,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ): Result<Boolean> {
        val response = storyApiService.sendListenProgress(
            entityId = entityId,
            listenDurationSeconds = listenDurationSeconds,
            playbackPositionSeconds = playbackPositionSeconds,
            totalDurationSeconds = totalDurationSeconds,
        )
        return when (response) {
            is NetworkResponse.Success, NetworkResponse.SuccessWithOutBody -> Result.Success(true)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun sendInteractiveStoryProgress(
        entityId: Long,
        interactDurationSeconds: Int,
    ): Result<Boolean> {
        val response = storyApiService.sendInteractiveStoryProgress(
            InteractiveStoryProgressBody(
                entityId = entityId,
                interactDuration = interactDurationSeconds,
            ),
        )
        return when (response) {
            is NetworkResponse.Success, NetworkResponse.SuccessWithOutBody -> Result.Success(true)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun getLastListened(): Result<List<LastListenedStory>> {
        val response = storyApiService.getLastListened(offset = 0, size = 1)
        if (response is NetworkResponse.Success && response.body.hasError) {
            return Result.Error(Error.Unknown)
        }
        return when (val result = response.mapEntitiesAllowEmpty(getList = { it.result }, mapItem = { it })) {
            is Result.Success -> Result.Success(
                result.data.mapNotNull { it.toDomain(RuntimeConfig.env.imageBaseUrl) },
            )
            is Result.Error -> result
        }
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
