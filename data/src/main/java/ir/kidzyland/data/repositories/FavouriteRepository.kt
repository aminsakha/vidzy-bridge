package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.source.FavouriteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IFavouriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavouriteRepository @Inject constructor(
    private val favouriteDataSource: FavouriteDataSource,
) : IFavouriteRepository {

    override suspend fun insertFav(postId: Long) {
        favouriteDataSource.insertFav(postId)
    }

    override suspend fun deleteFav(postId: Long) {
        favouriteDataSource.deleteFav(postId)
    }

    override suspend fun deleteAllFav() {
        favouriteDataSource.deleteAll()
    }

    override suspend fun isFav(postId: Long): Boolean {
        return favouriteDataSource.isFav(postId)
    }

    override suspend fun getFavourites(): Result<List<SingleStory>> {
        return favouriteDataSource.getFavStories()
    }

    override suspend fun favPost(postId: Long): Result<Unit> {
        return favouriteDataSource.favPost(postId)
    }

    override suspend fun unFavPost(postId: Long): Result<Unit> {
        return favouriteDataSource.unFavPost(postId)
    }

    override suspend fun getAllFavouritesStories(
        pageSize: Int
    ): Flow<PagingData<SingleStory>> {
        return favouriteDataSource.getAllFavouritesStories(pageSize).flow
    }


}