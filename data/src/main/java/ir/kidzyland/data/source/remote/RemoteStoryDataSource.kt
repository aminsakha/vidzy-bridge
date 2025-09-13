package ir.kidzyland.data.source.remote

import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.mappers.toEntity
import ir.kidzyland.data.models.body.AddPlayingTimeBody
import ir.kidzyland.data.models.body.RateStoryBody
import ir.kidzyland.data.models.body.RefreshTokenBody
import ir.kidzyland.data.models.body.Timestamp
import ir.kidzyland.data.models.response.SingleStoryItem
import ir.kidzyland.data.models.response.StoryListResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.HLSItem
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import retrofit2.HttpException
import java.net.HttpURLConnection
import javax.inject.Inject

class RemoteStoryDataSource @Inject constructor(
    private val storyApiService: StoryApiService,
    private val tagTreeApiService: TagTreeApiService,
    private val bannerApiService: BannerApiService,
    private val authApiService: AuthApiService,
    private val storyPreferences: StoryPreferences,
    private val cacher: Cacher,
    private val cachedStoryDataSource: CachedStoryDataSource,
) {
    suspend fun refreshToken(storyPreferences: StoryPreferences): Result<String> {
        if (!storyPreferences.isUserLoggedIn() && BuildConfig.FLAVOR == "playstore") {
            return Result.Success(BuildConfig.GUEST_TOKEN)
        }
        if (storyPreferences.refreshToken.isNullOrEmpty()) {
            return Result.Error(Error.Unknown)
        }

        if (!storyPreferences.isTokenExpired()) {
            return Result.Success(storyPreferences.userToken.toString())
        }

        return when (
            val response =
                storyPreferences.refreshToken?.let { authApiService.refreshToken(RefreshTokenBody(it)) }
        ) {
            is NetworkResponse.Success -> {
                response.body.let {
                    storyPreferences.apply {
                        updateToken(it.accessToken, it.refreshToken, it.expiresIn)
                    }
                    return Result.Success(it.accessToken)
                }
            }

            else -> {
                Result.Error(Error.NotLoggedIn)
            }
        }
    }

    /**
     * Get stories list page by page
     * @param page page number
     */

    suspend fun getAllStories(
        isLoggedIn: Boolean,
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?,
    ): Result<List<SingleStory>> {
        return when (
            val response =
                getStoriesResponseByAuthStatus(
                    isLoggedIn,
                    page,
                    pageSize,
                    query = query,
                    tags = tags
                )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->

                    return Result.Success(items.map { it.toDomain() })
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getHomePageStoriesFromServer(): Result<List<SingleStory>> {
        return when (
            val response =
                getStoriesResponseByAuthStatus(
                    storyPreferences.isUserLoggedIn(),
                    1,
                    50,
                    query = null,
                    tags = listOf("Homepage")
                )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    val storyItems = items.map { it.toDomain() }
                    cacher.saveHomePageStories(storyItems)
                    return Result.Success(storyItems)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getStory(
        isLoggedIn: Boolean,
        entityId: Long,
    ): Result<SingleStory> {
        return when (val response = getSingleStoryResponseByAuthStatus(isLoggedIn, entityId)) {
            is NetworkResponse.Success -> {
                response.body.let {
                    return Result.Success(it.entity.toDomain())
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun registerStory(
        entityId: Long,
    ): Result<StreamItem> {
        return when (
            val response =
                if (!storyPreferences.isUserLoggedIn() && storyPreferences.getGustPlayRemainCount() > 0) {
                    storyApiService.registerStoryForGuest(entityId)
                } else {
                    storyApiService.registerStory(entityId)
                }
        ) {
            is NetworkResponse.Success -> {
                response.body.let {
                    val userToken =
                        if (storyPreferences.isUserLoggedIn()) storyPreferences.userToken!! else if (BuildConfig.FLAVOR == "playstore") BuildConfig.GUEST_TOKEN else ""
                    return Result.Success(it.toDomain(userToken))
                }
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun registerStoryHLS(
        entityId: Long,
    ): Result<HLSItem> {
        return when (
            val response =
                if (!storyPreferences.isUserLoggedIn() && storyPreferences.getGustPlayRemainCount() > 0) {
                    storyApiService.registerStoryHLSForGuest(entityId)
                } else {
                    storyApiService.registerStoryHLS(entityId)
                }
        ) {
            is NetworkResponse.Success -> {
                response.body.let {
                    val userToken =
                        if (storyPreferences.isUserLoggedIn()) storyPreferences.userToken!! else if (BuildConfig.FLAVOR == "playstore") BuildConfig.GUEST_TOKEN else ""
                    return Result.Success(it.toDomain(userToken))
                }
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun getSuggestedStories(
        storyId: Int,
        isLoggedIn: Boolean,
    ): Result<List<SingleStory>> {
        return when (
            val response = if (isLoggedIn) {
                storyApiService.getSuggestedStories(storyId)
            } else {
                storyApiService.getSuggestedStoriesForGuest(storyId)
            }
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getSuggestedStoriesForSearch(code: String?): Result<List<SingleStory>> {
        return when (val response = storyApiService.getQueryStories(code)) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    private suspend fun getStoriesResponseByAuthStatus(
        isLoggedIn: Boolean,
        page: Int,
        pageSize: Int = 9,
        query: String? = null,
        tags: List<String>? = null,
    ): GenericResponse<StoryListResponse> {
        return if (isLoggedIn) {
            storyApiService.getAllAudioStories(
                page = page,
                pageSize = pageSize,
                query = query,
                tags = tags
            )
        } else {
            storyApiService.getAllAudioStoriesForGuest(
                page = page,
                pageSize = pageSize,
                query = query,
                tags = tags
            )
        }
    }

    private suspend fun getStoriesResponseForSearch(
        isLoggedIn: Boolean,
        page: Int,
        pageSize: Int = 9,
        query: String? = null,
        tags: List<String>? = null,
    ): GenericResponse<StoryListResponse> {
        return storyApiService.getAllProducts(
            page = page,
            pageSize = pageSize,
            name = query,
            tags = tags
        )
    }

    /**
     * Add user playing story time
     *
     * @param
     * @param startTimeSeconds
     * @param endTimeSeconds
     *
     */
    suspend fun createUserGameInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long,
    ): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn()) {
            return Result.Error(Error.NotLoggedIn)
        }

        return when (
            val response =
                storyApiService.createUserGameInfo(
                    AddPlayingTimeBody(
                        entityId,
                        storyName,
                        Timestamp(startTimeSeconds, 0),
                        Timestamp(endTimeSeconds, 0),
                        storyDurationTime
                    )
                )
        ) {
            is NetworkResponse.Success -> {
                Logger.d("Mehdi", "storyName =$storyName , duration = $storyDurationTime")
                Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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
    suspend fun searchForStory(page: Int, name: String): Result<List<SingleStory>> {
        return when (
            val response =
                getStoriesResponseForSearch(
                    isLoggedIn = storyPreferences.isUserLoggedIn(),
                    page = page,
                    query = name
                )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    private suspend fun getSingleStoryResponseByAuthStatus(
        isLoggedIn: Boolean,
        entityId: Long,
    ): GenericResponse<SingleStoryItem> {
        return if (isLoggedIn) {
            storyApiService.getSingleStory(entityId)
        } else {
            storyApiService.getSingleStoryForGuest(entityId)
        }
    }

    suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<TagTree>> {
        return when (val response =
            tagTreeApiService.getAllStoryDynamicTagTree(limitedCategories)) {
            is NetworkResponse.Success -> {
                val tagTrees = response.body.entities
                tagTrees?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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


    suspend fun getAllSubmittedStories(
        isLoggedIn: Boolean,
        page: Int,
        pageSize: Int
    ): Result<List<SingleStory>> {
        return when (
            val response =
                if (isLoggedIn) {
                    storyApiService.getAllSubmittedStories(
                        page = page,
                        pageSize = pageSize,
                    )
                } else {
                    storyApiService.getAllSubmittedStoriesForGuest(
                        page = page,
                        pageSize = pageSize,
                    )
                }
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    val mappedItems = items.map { it.toDomain() }
                    return Result.Success(mappedItems)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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
        tags: List<String>?,
        tagTrees: List<String>?,
    ): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getAllProducts(
                name = name,
                page = page,
                pageSize = pageSize,
                tags = tags,
                tagTrees = tagTrees
            )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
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
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getAllBanners(type: BannerType): Result<List<Banner>> {
        return when (val response = bannerApiService.getAllBanners(type = type.ordinal)) {
            is NetworkResponse.Success -> {
                val banners = response.body.entities
                banners?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getQueryStories(code: String, category: String): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getQueryStories(
                code = code
            )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    val mappedItems = items.map { it.toDomain() }
                    cachedStoryDataSource.removeStoriesByCategory(category)
                    cachedStoryDataSource.insertAllStories(mappedItems.map { it.toEntity(category) })
                    return Result.Success(mappedItems)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getAllCollectionAudioStories(
        collectionId: Long,
        isLoggedIn: Boolean,
        page: Int = 1,
        pageSize: Int = 100,
    ): Result<List<SingleStory>> {
        return when (
            val response =
                if (isLoggedIn) {
                    storyApiService.getAllCollectionAudioStories(
                        page = page,
                        pageSize = pageSize,
                        collectionId = collectionId
                    )
                } else {
                    storyApiService.getAllCollectionAudioStoriesForGuest(
                        page = page,
                        pageSize = pageSize,
                        collectionId = collectionId
                    )
                }
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories.let { items ->
                    val mappedItems = items.map { it.toDomain() }
                    return Result.Success(mappedItems)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getAllCollectionByAuthStatus(
        isLoggedIn: Boolean,
        page: Int = 1,
        pageSize: Int = 100,
    ): Result<List<ir.kidzyland.domain.models.Collection>> {
        return when (
            val response =
                if (isLoggedIn) {
                    storyApiService.getAllCollection(
                        page = page,
                        pageSize = pageSize,
                    )
                } else {
                    storyApiService.getAllCollectionForGuest(
                        page = page,
                        pageSize = pageSize,
                    )
                }
        ) {
            is NetworkResponse.Success -> {
                val collections = response.body.entities
                collections.let { items ->
                    val mappedItems = items.map { it.toDomain() }
                    return Result.Success(mappedItems)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getNewChunk(url: String, range: String): Result<ByteArray> {
        return try {
            val response =
                storyApiService.progressive(url, range, storyPreferences.userToken)
                    .byteStream().readBytes()

            if (response.isNotEmpty()) {
                Result.Success(response)
            } else {
                Result.Error(Error.EmptyResult)
            }
        } catch (e: Exception) {
            if (e is HttpException) {
                when (e.code()) {
                    410 -> Result.Error(Error.NotFound)
                    401 -> Result.Error(Error.TokenExpired)
                    else -> Result.Error(Error.Unknown)
                }
            }
            Logger.d("DOWNLOAD", "Exception =$e , ${e.message} = ${e.cause}")

            Result.Error(Error.Unknown)
        }
    }

    suspend fun rateStory(storyBody: RateStoryBody): Result<Boolean> {
        return when (val response = storyApiService.rateStory(storyBody)) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.isSuccess)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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

    suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport> {
        return when (val response = storyApiService.getRatingReportByStoryId(storyId)) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.toDomain())
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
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