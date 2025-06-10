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
import ir.kidzyland.data.models.response.StoryItem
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
import ir.kidzyland.domain.models.HomeTagTree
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
                response.body.singleResult.let {
                    storyPreferences.apply {
                        updateToken(it?.accessToken, it?.refreshToken)
                    }
                    return it?.let {
                        Result.Success(it.accessToken)
                    } ?: kotlin.run {
                        Result.Error(Error.EmptyResult)
                    }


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
        pageSize: Int,
        query: String?,
    ): Result<List<SingleStory>> {
        return when (
            val response =
                getStoriesResponseByAuthStatus(
                    isLoggedIn,
                    pageSize,
                    query = query,
                )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories.let { items ->
                    return Result.Success(items?.map { it.toDomain() } ?: emptyList())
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

    suspend fun getHomePageStoriesFromServer(): Result<List<SingleStory>> {
        return when (
            val response =
                getStoriesResponseByAuthStatus(
                    storyPreferences.isUserLoggedIn(),
                    50,
                    query = null,
                )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories.let { items ->
                    val storyItems = items?.map { it.toDomain() }
                    return storyItems?.let {
                        cacher.saveHomePageStories(storyItems)
                        Result.Success(storyItems)
                    } ?: run {
                        Result.Error(Error.EmptyResult)
                    }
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

    suspend fun getStory(
        isLoggedIn: Boolean,
        entityId: Long,
    ): Result<SingleStory> {
        return when (val response = getSingleStoryResponseByAuthStatus(isLoggedIn, entityId)) {
            is NetworkResponse.Success -> {
                response.body.result?.get(0)?.let {
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.AccessDenied)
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
                response.body.singleResult?.let {
                    val userToken =
                        if (storyPreferences.isUserLoggedIn()) storyPreferences.userToken!! else if (BuildConfig.FLAVOR == "playstore") BuildConfig.GUEST_TOKEN else ""
                    return Result.Success(it.toDomain(userToken))
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    //todo , will fix in future
    suspend fun registerStoryHLS(
        entityId: Long,
    ): Result<HLSItem> {
        return when (
            val response = storyApiService.registerStoryHLS(entityId)

        ) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    val userToken =
                        if (storyPreferences.isUserLoggedIn()) storyPreferences.userToken!! else if (BuildConfig.FLAVOR == "playstore") BuildConfig.GUEST_TOKEN else ""
                    return Result.Success(it.toDomain(userToken))
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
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

    suspend fun getSuggestedStoriesForSearch(code: String?): Result<List<SingleStory>> {
        return when (val response = storyApiService.getQueryStories(code)) {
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

    private suspend fun getStoriesResponseByAuthStatus(
        isLoggedIn: Boolean,
        pageSize: Int = 50,
        query: String? = null,
    ): GenericResponse<StoryItem> {
        return if (isLoggedIn) {
            storyApiService.getAllAudioStories(
                offset = 0,
                pageSize = pageSize,
                query = query,
            )
        } else {
            storyApiService.getAllAudioStoriesForGuest(
                offset = 0,
                pageSize = pageSize,
                query = query,
            )
        }
    }

    private suspend fun getStoriesResponseForSearch(
        isLoggedIn: Boolean,
        page: Int,
        pageSize: Int = 9,
        query: String? = null,
    ): GenericResponse<StoryItem> {
        return storyApiService.getAllProducts(
            page = page,
            pageSize = pageSize,
            name = query,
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

    private suspend fun getSingleStoryResponseByAuthStatus(
        isLoggedIn: Boolean,
        entityId: Long,
    ): GenericResponse<StoryItem> {
        return if (isLoggedIn) {
            storyApiService.getSingleStory(entityId)
        } else {
            storyApiService.getSingleStoryForGuest(entityId)
        }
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
                val stories = response.body.result
                stories?.let { items ->
                    val mappedItems = items.map { it.toDomain() }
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

    suspend fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getAllProducts(
                name = name,
                page = page,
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

    suspend fun getAllBanners(type: BannerType): Result<List<Banner>> {
        return when (val response = bannerApiService.getAllBanners(type = type.name)) {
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

    suspend fun getQueryStories(code: String, category: String): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getQueryStories(
                code = code
            )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories?.let { items ->
                    val mappedItems = items.map { it.toDomain() }
                    cachedStoryDataSource.removeStoriesByCategory(category)
                    cachedStoryDataSource.insertAllStories(mappedItems.map { it.toEntity(category) })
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
                val stories = response.body.result
                stories?.let { items ->
                    val mappedItems = items.map { it.toDomain() }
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

    suspend fun getAllProductsOfCategory(
        categoryName: String,
        offset: Int = 0,
        pageSize: Int = 50,
    ): Result<List<SingleStory>> {
        return when (
            val response = storyApiService.getAllProductsOfCategory(
                offset = offset,
                pageSize = pageSize,
                categoryName = categoryName
            )
        ) {
            is NetworkResponse.Success -> {
                val stories = response.body.result
                stories?.let { items ->
                    val mappedItems = items.map { it.toDomain() }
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
                val collections = response.body.result
                collections?.let { items ->
                    val mappedItems = items.map { it.toDomain() }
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
                response.body?.singleResult?.let {
                    Result.Success(it.isSuccess)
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

    suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport> {
        return when (val response = storyApiService.getRatingReportByStoryId(storyId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    Result.Success(it.toDomain())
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