package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.FavoriteApiService
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.paging.AllFavouritesStoriesPagingSource
import ir.kidzyland.data.source.paging.ErrorPagingSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Story
import javax.inject.Inject

class FavouriteRemoteDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val favoriteApiService: FavoriteApiService,
) {

    suspend fun getFavStories(): Result<List<Story>> {
        return favoriteApiService.getMyFavoriteStories().mapEntitiesOrError(
            getList = {
                it.result ?: emptyList()
            },
            mapItem = {
                it.toDomain()
            }
        )
    }

    fun getAllFavouritesStories(
        pageSize: Int,
    ): Pager<Int, Story> {
        if (!storyPreferences.isUserLoggedIn())
            return Pager(
                config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
                pagingSourceFactory = { ErrorPagingSource() }
            )
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                AllFavouritesStoriesPagingSource(
                    favoriteApiService = favoriteApiService
                )
            }
        )
    }

    suspend fun favPost(postId: Long): Result<Unit> {
        return favoriteApiService.favPost(postId).mapSuccessOrError()
    }

    suspend fun unFavPost(postId: Long): Result<Unit> {
        return favoriteApiService.unFavPost(postId).mapSuccessOrError()
    }
}
