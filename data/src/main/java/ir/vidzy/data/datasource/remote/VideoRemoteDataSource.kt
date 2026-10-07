package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRemoteDataSource @Inject constructor(private val videoApiService: VideoApiService) {
    suspend fun getRelatedVideos(
        videoId: Long,
        page: Int,
        pageSize: Int = 50,
    ): Result<List<Video>> =
        videoApiService
            .getRelatedVideos(
                videoId = videoId,
                offset = calculateOffsetFromPageNum(page),
                pageSize = pageSize,
            )
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                allowEmpty = page > 1,
            )

    suspend fun getVideo(videoId: Long): Result<Video> =
        videoApiService
            .getVideoHash(videoId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.Unknown,
            )

    suspend fun getNextVideo(videoId: Long): Result<Video> =
        videoApiService
            .getNextVideo(videoId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.Unknown,
            )

    /** Get the home page's data (banners and videos) */
    suspend fun getHomePageData(page: Int): Result<List<HomeSection>> =
        videoApiService
            .getHomePageData(calculateOffsetFromPageNum(page))
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound,
            )

    /** Stream */
    suspend fun registerVideoForStream(
        videoId: Long,
        flavor: String,
        userToken: String?,
    ): Result<Stream> =
        videoApiService
            .registerHlsVideoV5(videoId, flavor)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain(userToken = userToken ?: "") },
                onApiError = { code, body, message ->
                    when (code) {
                        HttpURLConnection.HTTP_FORBIDDEN -> Error.AccessDenied
                        HttpURLConnection.HTTP_NOT_FOUND -> Error.NotFound
                        427 -> Error.FinishedMovieFreemium
                        428 -> Error.FinishedEpisodeFreemium
                        else -> Error.ServerError(message)
                    }
                },
                nullError = Error.Unknown,
            )

    /** Download */
    suspend fun downloadRequest(entityId: Long, marketType: String): Result<Boolean> =
        videoApiService
            .downloadRequest(entityId, marketType)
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
                nullError = Error.Unknown,
            )

    suspend fun publishDownloadEvent(entityId: Long) {
        videoApiService.publishDownloadEvent(entityId).mapSuccessOrError()
    }

    /** Films */
    suspend fun getAllFilms(filmName: String, page: Int, pageSize: Int): Result<List<Video>> =
        videoApiService
            .getAllFilms(filmName, calculateOffsetFromPageNum(page, pageSize), pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound,
                allowEmpty = page > 1,
            )

    suspend fun saveWatchTime(
        entityId: Long,
        watchDurationSeconds: Long,
        playbackPositionSeconds: Long,
        totalDurationSeconds: Long,
        marketType: String,
    ): Result<Boolean> =
        videoApiService
            .saveWatchTime(
                entityId = entityId,
                watchDurationSeconds = watchDurationSeconds,
                playbackPositionSeconds = playbackPositionSeconds,
                totalDurationSeconds = totalDurationSeconds,
                marketType = marketType,
            )
            .mapEntityOrError(getOne = { it.singleResult }, mapOne = { it })

    /** activity info */
    suspend fun getUserActivityInfo(entityId: Long): Result<ProductInfo> =
        videoApiService
            .getUserActivityInfo(entityId)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.NotFound,
            )

    /** like */
    suspend fun likeProductToggleAction(postId: Long, isLiked: Boolean): Result<Unit> {
        return if (isLiked) removeLikeProduct(postId) else likeProduct(postId)
    }

    private suspend fun likeProduct(postId: Long): Result<Unit> =
        videoApiService.likeProduct(postId).mapSuccessOrError()

    private suspend fun removeLikeProduct(postId: Long): Result<Unit> =
        videoApiService.removeLikeProduct(postId).mapSuccessOrError()

    /** dislike */
    suspend fun dislikeProductToggleAction(postId: Long, isDisliked: Boolean): Result<Unit> {
        return if (isDisliked) removeDislikeProduct(postId) else dislikeProduct(postId)
    }

    private suspend fun dislikeProduct(postId: Long): Result<Unit> =
        videoApiService.dislikeProduct(postId).mapSuccessOrError()

    private suspend fun removeDislikeProduct(postId: Long): Result<Unit> =
        videoApiService.removeDislikeProduct(postId).mapSuccessOrError()

    suspend fun getVideoListByTag(
        tags: List<String>,
        page: Int,
        pageSize: Int = 50,
    ): Result<List<Video>> =
        videoApiService
            .getTagDataList(calculateOffsetFromPageNum(page, pageSize), pageSize, tags)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                allowEmpty = page > 1,
            )

    suspend fun userCanWatch(entityId: Long, flavor: String): Result<Boolean> =
        videoApiService
            .userCanWatch(entityId, flavor)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.Unknown,
            )
}
