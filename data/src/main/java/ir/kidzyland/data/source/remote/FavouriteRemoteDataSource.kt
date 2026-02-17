package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.FavoriteApiService
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.source.paging.AllFavouritesStoriesPagingSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.data.util.toLoadResult
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Story
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavouriteRemoteDataSource @Inject constructor(
    private val favoriteApiService: FavoriteApiService,
) {

    suspend fun getRecentFavouriteStories(): Result<List<Story>> {
        return favoriteApiService.getMyFavoriteStories().mapEntitiesOrError(
            getList = {
                it.result ?: emptyList()
            },
            mapItem = {
                it.toDomain()
            }
        )
    }

    fun getAllFavouriteStories(
        pageSize: Int,
    ): Pager<Int, Story> {
        return Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = pageSize,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                AllFavouritesStoriesPagingSource(
                    loadResult = { offset, pageSize, currentPage ->
                        favoriteApiService.getMyFavoriteStories(
                            offset = offset,
                            pageSize = pageSize,
                        ).toLoadResult(
                            currentPage = currentPage,
                            pageSize = pageSize,
                        ) { response ->
                            response.result?.map { it.toDomain() } ?: emptyList()
                        }
                    }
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
