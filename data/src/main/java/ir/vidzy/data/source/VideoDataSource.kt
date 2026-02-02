package ir.vidzy.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.source.paging.GetAllFilmPagingSource
import ir.vidzy.data.source.paging.GetRelatedVideosPagingSource
import ir.vidzy.data.source.paging.GetVideoListByTagPagingSource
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
    private val videoApiService: VideoApiService
) : BaseDataSource() {

    fun getDefaultQuality(): String = preferences.defaultVideoQuality

    suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> =
        videoApiService.getRelatedVideos(videoId, calculateOffsetFromPageNum(page))
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.Unknown
            )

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

    suspend fun getVideo(videoId: Long): Result<Video> =
        videoApiService.getVideoHash(videoId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.Unknown
            )

    suspend fun getNextVideo(videoId: Long): Result<Video> =
        videoApiService.getNextVideo(videoId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.Unknown
            )

    suspend fun createPlayedEvent(entityId: Long, postId: Long) {
        videoApiService.createPlayEvent(entityId, postId)
    }

    /**
     * Get the home page's data (banners and videos)
     */
    suspend fun getHomePageData(page: Int): Result<List<HomeSection>> =
        videoApiService.getHomePageData(calculateOffsetFromPageNum(page))
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound
            )

    /**
     * Stream
     */
    suspend fun registerVideoForStream(
        videoId: Long,
        flavor: String,
    ): Result<Stream> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.registerHlsVideoV5(videoId, getDefaultQuality(), flavor)
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = {
                        it.toDomain(
                            userToken = preferences.userToken ?: "",
                            defaultQuality = preferences.defaultVideoQuality
                        )
                    },
                    onApiError = { code, body, message ->
                        when (code) {
                            HttpURLConnection.HTTP_FORBIDDEN -> Error.AccessDenied
                            HttpURLConnection.HTTP_NOT_FOUND -> Error.NotFound
                            427 -> Error.FinishedMovieFreemium
                            428 -> Error.FinishedEpisodeFreemium
                            else -> Error.ServerError(message)
                        }
                    },
                    nullError = Error.Unknown
                )
        }

    /**
     * Download
     */

    suspend fun downloadRequest(entityId: Long, marketType: String): Result<Boolean> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.downloadRequest(entityId, marketType)
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = { it },
                    onApiError = { code, body, message ->
                        when (code) {
                            HttpURLConnection.HTTP_FORBIDDEN -> Error.AccessDenied
                            HttpURLConnection.HTTP_NOT_FOUND -> Error.NotFound
                            else -> Error.ServerError(message)
                        }
                    },
                    nullError = Error.Unknown
                )
        }

    suspend fun publishDownloadEvent(entityId: Long) {
        videoApiService.publishDownloadEvent(entityId)
            .mapSuccessOrError()
    }

    /**
     * Films
     */

    suspend fun getAllFilms(filmName: String, page: Int, pageSize: Int): Result<List<Video>> =
        videoApiService.getAllFilms(
            filmName,
            calculateOffsetFromPageNum(page, pageSize),
            pageSize
        ).mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() },
            emptyError = Error.NotFound
        )

    fun getAllFilmsPaging(pageSize: Int): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = { GetAllFilmPagingSource(videoApiService) }
    )

    suspend fun getFilmsBanners(): Result<List<Banner>> =
        videoApiService.getFilmsBanners()
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound
            )

    fun getAllowedWatchTimeFilm() = preferences.allowedWatchTimeFilm

    fun getFilmWatchTimeInterval() =
        preferences.howMuchMinutesShouldFilmWatchTimeToBeSentToBackend

    suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String
    ): Result<Boolean> =
        videoApiService.saveWatchTime(entityId, watchTime, marketType)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )

    /**
     * activity info
     */

    suspend fun getUserActivityInfo(entityId: Long): Result<ProductInfo> =
        videoApiService.getUserActivityInfo(entityId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.NotFound
            )

    /** like */
    suspend fun likeProductToggleAction(postId: Long, isLiked: Boolean): Result<Unit> {
        return if (isLiked)
            removeLikeProduct(postId)
        else
            likeProduct(postId)
    }

    private suspend fun likeProduct(postId: Long): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.likeProduct(postId).mapSuccessOrError()
        }

    private suspend fun removeLikeProduct(postId: Long): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.removeLikeProduct(postId).mapSuccessOrError()
        }

    /** dislike */
    suspend fun dislikeProductToggleAction(postId: Long, isDisliked: Boolean): Result<Unit> {
        return if (isDisliked)
            removeDislikeProduct(postId)
        else
            dislikeProduct(postId)
    }

    private suspend fun dislikeProduct(postId: Long): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.dislikeProduct(postId).mapSuccessOrError()
        }

    private suspend fun removeDislikeProduct(postId: Long): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.removeDislikeProduct(postId).mapSuccessOrError()
        }

    suspend fun getVideoListByTag(
        tags: List<String>,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Video>> =
        videoApiService.getTagDataList(
            calculateOffsetFromPageNum(page, pageSize),
            pageSize,
            tags
        ).mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() },
            emptyError = Error.NotFound
        )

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

    suspend fun userCanWatch(entityId: Long, flavor: String): Result<Boolean> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.userCanWatch(entityId, flavor)
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = { it },
                    nullError = Error.Unknown
                )
        }

}
