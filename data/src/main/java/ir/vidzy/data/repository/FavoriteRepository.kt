package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.FavoriteLocalDataSource
import ir.vidzy.data.datasource.remote.FavoriteRemoteDataSource
import ir.vidzy.data.extension.mapSuccessResultOrError
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IFavoriteRepository
import javax.inject.Inject

class FavoriteRepository @Inject constructor(
    private val favRemoteDataSource: FavoriteRemoteDataSource,
    private val favLocalDataSource: FavoriteLocalDataSource
) : IFavoriteRepository {

    override suspend fun getFavouritesFromServerAndSaveInDb() {
        favRemoteDataSource.getFavouriteVideos(page = 1, pageSize = 100)
            .mapSuccessResultOrError {
                val faves = it.map { item -> item.postId }
                favLocalDataSource.insertAllFav(faves)
            }
    }

    override suspend fun getFavorites(pageNum: Int, pageSize: Int): Result<List<Video>> =
        requireLogin(favLocalDataSource::userNotLoggedIn) {
            favRemoteDataSource.getFavouriteVideos(pageNum, pageSize)
        }

    override suspend fun addToFavorites(entityId: Long, postId: Long): Result<Unit> =
        requireLogin(favLocalDataSource::userNotLoggedIn) {
            favRemoteDataSource.addToFavourites(entityId, postId)
                .mapSuccessResultOrError {
                    favLocalDataSource.insertFav(postId)
                }
        }

    override suspend fun removeFromFavorites(entityId: Long, postId: Long): Result<Unit> =
        requireLogin(favLocalDataSource::userNotLoggedIn) {
            favRemoteDataSource.removeFromFavourites(entityId, postId)
                .mapSuccessResultOrError {
                    favLocalDataSource.deleteFav(postId)
                }
        }

    override suspend fun isFav(postId: Long): Boolean {
        return favLocalDataSource.isFav(postId)
    }

}