package ir.vidzy.data.source

import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class FavouriteDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val favDAO: FavDAO
) : BaseDataSource() {

    /**
     * Fav & unFave
     */
    suspend fun getFavouriteVideos(page: Int, pageSize: Int): Result<List<Video>> =
        requireLogin(::userNotLoggedIn) {
            videoApiService
                .getFavourites(calculateOffsetFromPageNum(page, pageSize), pageSize)
                .mapEntitiesOrError(
                    getList = { it.result },
                    mapItem = { it.toDomain() }
                )
        }

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.addToFavourites(entityId, postId)
                .mapSuccessOrError {
                    insertFav(postId)
                }
        }

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> =
        requireLogin(::userNotLoggedIn) {
            videoApiService.removeFromFavourites(entityId, postId)
                .mapSuccessOrError {
                    deleteFav(postId)
                }
        }

    suspend fun getFavouritesFromServerAndSaveInDb() {
        when (val response = getFavouriteVideos(page = 1, pageSize = 100)) {
            is Result.Success -> {
                val faves = response.data.map {
                    it.postId
                }
                insertAllFav(faves)
            }

            is Result.Error -> Result.Error(Error.Unknown)
        }
    }


    /**
     * Favourite dao function implementation
     */
    suspend fun insertFav(postId: Long) {
        favDAO.insert(FavEntity(postId))
    }

    suspend fun insertAllFav(postIds: List<Long>) {
        favDAO.insertAll(postIds.map { FavEntity(it) })
    }

    suspend fun deleteFav(postId: Long) {
        favDAO.remove(postId)
    }

    suspend fun isFav(postId: Long): Boolean {
        return favDAO.isFav(postId)
    }

}