package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteRemoteDataSource @Inject constructor(
    private val videoApiService: VideoApiService
) {

    suspend fun getFavouriteVideos(page: Int, pageSize: Int): Result<List<Video>> =
        videoApiService
            .getFavourites(calculateOffsetFromPageNum(page, pageSize), pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() }
            )

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> =
        videoApiService.addToFavourites(entityId, postId)
            .mapSuccessOrError()

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> =
        videoApiService.removeFromFavourites(entityId, postId)
            .mapSuccessOrError()
}
