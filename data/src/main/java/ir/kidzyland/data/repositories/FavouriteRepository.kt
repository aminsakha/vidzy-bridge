package ir.kidzyland.data.repositories

import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.local.FavouriteLocalDataSource
import ir.kidzyland.data.source.remote.FavouriteRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.base.onResult
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IFavouriteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavouriteRepository @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val favouriteRemoteDataSource: FavouriteRemoteDataSource,
    private val favouriteLocalDataSource: FavouriteLocalDataSource,
) : BaseRepository, IFavouriteRepository {

    override suspend fun insertFav(postId: Long) {
        favouriteLocalDataSource.insertFav(postId)
    }

    override suspend fun deleteFav(postId: Long) {
        favouriteLocalDataSource.deleteFav(postId)
    }

    override suspend fun deleteAllFav() {
        favouriteLocalDataSource.deleteAll()
    }

    override suspend fun isFav(postId: Long): Boolean {
        return favouriteLocalDataSource.isFav(postId)
    }

    override suspend fun getFavourites(): Result<List<SingleStory>> {
        return favouriteRemoteDataSource.getFavStories()
    }

    override suspend fun favPost(postId: Long): Result<Unit> {

        return requireLogin { favouriteRemoteDataSource.favPost(postId) }
    }

    override suspend fun unFavPost(postId: Long): Result<Unit> {
        return requireLogin { favouriteRemoteDataSource.unFavPost(postId) }
    }

    override suspend fun getAllFavouritesStories(
        pageSize: Int
    ): Flow<PagingData<SingleStory>> {
        return favouriteRemoteDataSource.getAllFavouritesStories(pageSize).flow
    }

    fun getFavouritesFromServerAndSaveInDb() {
        CoroutineScope(Dispatchers.IO).launch {
            getFavourites().onResult { data ->
                data?.let {
                    val faves = data.map { it.id }
                    favouriteLocalDataSource.insertAllFav(faves)
                }
            }
        }
    }
}
