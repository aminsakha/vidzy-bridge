package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.source.FavouriteRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IFavouriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavouriteRepository @Inject constructor(
    private val favouriteRemoteDataSource: FavouriteRemoteDataSource,
) : IFavouriteRepository {

    override suspend fun insertFav(postId: Long) {
        favouriteRemoteDataSource.insertFav(postId)
    }

    override suspend fun deleteFav(postId: Long) {
        favouriteRemoteDataSource.deleteFav(postId)
    }

    override suspend fun deleteAllFav() {
        favouriteRemoteDataSource.deleteAll()
    }

    override suspend fun isFav(postId: Long): Boolean {
        return favouriteRemoteDataSource.isFav(postId)
    }

    override suspend fun getFavourites(): Result<List<SingleStory>> {
        return favouriteRemoteDataSource.getFavStories()
    }

    override suspend fun favPost(postId: Long): Result<Unit> {
        return favouriteRemoteDataSource.favPost(postId)
    }

    override suspend fun unFavPost(postId: Long): Result<Unit> {
        return favouriteRemoteDataSource.unFavPost(postId)
    }

    override suspend fun getAllFavouritesStories(
        pageSize: Int
    ): Flow<PagingData<SingleStory>> {
        return favouriteRemoteDataSource.getAllFavouritesStories(pageSize).flow
    }


}