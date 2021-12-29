package ir.vidzy.data.repository

import ir.vidzy.data.source.FavouriteDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IFavouriteRepository
import javax.inject.Inject

class FavouriteRepository @Inject constructor(private val favouriteDataSource: FavouriteDataSource) :
    IFavouriteRepository {

    override suspend fun getFavourites(pageNum: Int, pageSize: Int): Result<List<Video>> {
        return favouriteDataSource.getFavouriteVideos(pageNum, pageSize)
    }

    override suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> {
        return favouriteDataSource.addToFavourites(entityId, postId)
    }

    override suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> {
        return favouriteDataSource.removeFromFavourites(entityId, postId)
    }

    override fun getFavouritesFromServerAndSaveInDb() {
        return favouriteDataSource.getFavouritesFromServerAndSaveInDb()
    }

    override suspend fun insertFav(postId: Long) {
        favouriteDataSource.insertFav(postId)
    }

    override suspend fun insertAllFav(postIds: List<Long>) {
        favouriteDataSource.insertAllFav(postIds)
    }

    override suspend fun deleteFav(postId: Long) {
        favouriteDataSource.deleteFav(postId)
    }

    override suspend fun getAllFavFromDb(): List<Long>? {
        return favouriteDataSource.getAllFavFromDb()
    }

    override suspend fun isFav(postId: Long): Boolean {
        return favouriteDataSource.isFav(postId)
    }

    override suspend fun deleteAllFav() {
        favouriteDataSource.deleteAll()
    }
}