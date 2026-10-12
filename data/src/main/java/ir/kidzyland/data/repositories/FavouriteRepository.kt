package ir.kidzyland.data.repositories

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.paging.ErrorPagingSource
import ir.kidzyland.data.source.remote.FavouriteRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.repositories.IFavouriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FavouriteRepository
@Inject
constructor(
    override val storyPreferences: StoryPreferences,
    private val favouriteRemoteDataSource: FavouriteRemoteDataSource,
) : BaseRepository, IFavouriteRepository {

    override suspend fun getFavourites(): Result<List<Story>> {
        return favouriteRemoteDataSource.getRecentFavouriteStories()
    }

    override suspend fun favPost(postId: Long): Result<Unit> {

        return requireLogin { favouriteRemoteDataSource.favPost(postId) }
    }

    override suspend fun unFavPost(postId: Long): Result<Unit> {
        return requireLogin { favouriteRemoteDataSource.unFavPost(postId) }
    }

    override suspend fun getAllFavouritesStories(pageSize: Int): Flow<PagingData<Story>> {
        return if (!storyPreferences.isUserLoggedIn()) {
            Pager<Int, Story>(
                    config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
                    pagingSourceFactory = { ErrorPagingSource() },
                )
                .flow
        } else {
            favouriteRemoteDataSource.getAllFavouriteStories(pageSize).flow
        }
    }
}
