package ir.vidzy.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzy.logger.Logger
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.paging.GetAllFilmPagingSource
import ir.vidzy.data.source.paging.GetRelatedVideosPagingSource
import ir.vidzy.data.source.paging.GetVideoListByTagPagingSource
import ir.vidzy.data.source.paging.SearchVideoPagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import java.net.HttpURLConnection
import javax.inject.Inject

class VideoDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val authApiService: AuthApiService,
    private val vidzyPreferences: VidzyPreferences,
) {

    fun getToken(): String? = vidzyPreferences.userToken

    fun isUserLogin() = vidzyPreferences.isUserLoggedIn()

    suspend fun refreshToken(): Result<String> {
        if (vidzyPreferences.refreshToken.isNullOrEmpty())
            Result.Error(Error.Unknown)

        if (vidzyPreferences.isTokenExpired()) {
            return when (val response =
                vidzyPreferences.refreshToken?.let { authApiService.refreshToken(it) }) {
                is NetworkResponse.Success -> {
                    response.body.singleResult?.let {
                        vidzyPreferences.userToken = it.accessToken
                        vidzyPreferences.refreshToken = it.refreshToken
                        vidzyPreferences.updateTokenTime()
                        return Result.Success(it.accessToken)
                    }
                    Result.Error(Error.NotLoggedIn)
                }

                else -> {
                    Result.Error(Error.NotLoggedIn)
                }
            }
        } else {
            return vidzyPreferences.userToken?.let {
                Result.Success(it)
            } ?: kotlin.run {
                Result.Error(Error.NotLoggedIn)
            }
        }
    }

    fun getDefaultQuality(): String = vidzyPreferences.defaultVideoQuality

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getRelatedVideos(videoId, calculateOffsetFromPageNum(page))) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain() })
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun getRelatedVideosPaging(videoId: Long, pageSize: Int): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            GetRelatedVideosPagingSource(
                api = videoApiService,
                videoId = videoId
            )
        }
    )

    suspend fun getVideo(videoId: Long): Result<Video> {
        return when (val response = videoApiService.getVideoHash(videoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getNextVideo(videoId: Long): Result<Video> {
        return when (val response = videoApiService.getNextVideo(videoId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun createPlayedEvent(entityId: Long, postId: Long) {
        videoApiService.createPlayEvent(entityId, postId)
    }

    fun getAllowedEpisodeNumber() = vidzyPreferences.allowedEpisodeNumber

    /**
     * Get the home page's data (banners and videos)
     */
    suspend fun getHomePageData(page: Int): Result<List<HomeSection>> {
        return when (val response =
            videoApiService.getHomePageData(calculateOffsetFromPageNum(page))) {
            is NetworkResponse.Success -> {
                response.body.result?.let { listItem ->
                    if (listItem.isNotEmpty()) {
                        return Result.Success(listItem.map { it.toDomain() })
                    }
                }
                return Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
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
     * Search For videos
     */
    suspend fun searchForVideo(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            videoApiService.searchForVideo(calculateOffsetFromPageNum(page), name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain() })
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun searchForVideoPaging(pageSize: Int, name: String): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { SearchVideoPagingSource(videoApiService, name) }
    )


    suspend fun searchFilm(page: Int, name: String): Result<List<Video>> {
        return when (val response =
            videoApiService.searchFilm(calculateOffsetFromPageNum(page), name = name)) {
            is NetworkResponse.Success -> {
                response.body.result?.let { item ->
                    if (item.isNotEmpty())
                        return Result.Success(item.map { it.toDomain() })
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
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
     * Stream
     */
    suspend fun registerVideoForStream(
        videoId: Long,
        flavor: String,
    ): Result<Stream> {

        if (!isUserLogin())
            return Result.Error(Error.NotLoggedIn)

        return when (val response =
            videoApiService.registerHlsVideoV5(videoId, getDefaultQuality(), flavor)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { item ->
                    val userToken = vidzyPreferences.userToken
                    userToken?.let {
                        Result.Success(
                            item.toDomain(
                                it,
                                vidzyPreferences.defaultVideoQuality
                            )
                        )
                    } ?: kotlin.run {
                        Result.Error(Error.Unknown)
                    }
                } ?: run { Result.Error(Error.Unknown) }
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    427 -> Result.Error(Error.FinishedMovieFreemium)
                    428 -> Result.Error(Error.FinishedEpisodeFreemium)
                    else -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }


    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }

    /**
     * Download
     */

    suspend fun downloadRequest(entityId: Long, marketType: String): Result<Boolean> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response =
            videoApiService.downloadRequest(entityId, marketType)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let { item ->
                    return vidzyPreferences.userToken?.let {
                        Result.Success(item)
                    } ?: kotlin.run {
                        Result.Error(Error.NotLoggedIn)
                    }
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun publishDownloadEvent(entityId: Long) {
        return when (val result = videoApiService.publishDownloadEvent(entityId)) {
            is NetworkResponse.Success -> {
                Logger.d(
                    "newD",
                    "publishDownloadEvent success"
                )
            }

            else -> {
                Logger.d(
                    "newD",
                    "publishDownloadEvent failed"
                )
            }
        }
    }


    /**
     * Films
     */

    suspend fun getAllFilms(filmName: String, page: Int, pageSize: Int): Result<List<Video>> {
        return when (val response =
            videoApiService.getAllFilms(
                filmName,
                calculateOffsetFromPageNum(page, pageSize),
                pageSize
            )) {
            is NetworkResponse.Success -> {
                response.body.result?.let { list ->
                    Result.Success(list.map { item ->
                        item.toDomain()
                    })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun getAllFilmsPaging(pageSize: Int): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { GetAllFilmPagingSource(videoApiService) }
    )

    suspend fun getFilmsBanners(): Result<List<Banner>> {
        return when (val response = videoApiService.getFilmsBanners()) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    Result.Success(response.body.result.map { item -> item.toDomain() })
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun getAllowedWatchTimeFilm() = vidzyPreferences.allowedWatchTimeFilm

    fun getFilmWatchTimeInterval() =
        vidzyPreferences.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend

    suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String
    ): Result<Boolean> {
        return when (val response =
            videoApiService.saveWatchTime(
                entityId, watchTime, marketType
            )) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.singleResult!!)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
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
     * activity info
     */

    suspend fun getUserActivityInfo(entityId: Long): Result<ProductInfo> {
        return when (val response = videoApiService.getUserActivityInfo(entityId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    Result.Success(it.toDomain())
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun likeProduct(postId: Long): Result<Unit> {
        if (!isUserLogin())
            return Result.Error(Error.NotLoggedIn)

        when (val response = videoApiService.likeProduct(postId)) {
            is NetworkResponse.Success -> {
                return Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun removeLikeProduct(
        postId: Long
    ): Result<Unit> {
        if (!isUserLogin())
            return Result.Error(Error.NotLoggedIn)

        when (val response = videoApiService.removeLikeProduct(postId)) {
            is NetworkResponse.Success -> {
                return Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun dislikeProduct(
        postId: Long
    ): Result<Unit> {
        if (!isUserLogin())
            return Result.Error(Error.NotLoggedIn)

        when (val response = videoApiService.dislikeProduct(postId)) {
            is NetworkResponse.Success -> {

                return Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun removeDislikeProduct(
        postId: Long
    ): Result<Unit> {
        if (!isUserLogin())
            return Result.Error(Error.NotLoggedIn)

        when (val response = videoApiService.removeDislikeProduct(postId)) {
            is NetworkResponse.Success -> {
                return Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getVideoListByTag(
        tags: List<String>,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Video>> {
        return when (val response = videoApiService.getTagDataList(
            calculateOffsetFromPageNum(page, pageSize),
            pageSize,
            tags
        )) {
            is NetworkResponse.Success -> {
                response.body.result?.let { items ->
                    if (items.isNotEmpty()) {
                        return Result.Success(items.map { it.toDomain() })
                    }
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun getVideoListByTagPaging(
        tags: List<String>,
        pageSize: Int
    ): Pager<Int, Video> =
        Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { GetVideoListByTagPagingSource(videoApiService, tags) }
        )

    suspend fun userCanWatch(entityId: Long, flavor: String): Result<Boolean> {
        if (!isUserLogin())
            return Result.Error(Error.NotLoggedIn)

        when (val response = videoApiService.userCanWatch(entityId, flavor)) {
            is NetworkResponse.Success -> {
                val singleResult =
                    response.body.singleResult ?: return Result.Error(Error.Unknown)
                return Result.Success(singleResult)
            }

            is NetworkResponse.ApiError -> {
                return Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                return Result.Error(Error.Internet)
            }

            else -> {
                return Result.Error(Error.Unknown)
            }
        }
    }


}
