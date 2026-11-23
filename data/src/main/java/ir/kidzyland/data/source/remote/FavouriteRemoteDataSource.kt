package ir.kidzyland.data.source.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.FavoriteApiService
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.story.toDomain
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.source.paging.OffsetPagingSource
import ir.kidzyland.data.util.mapEntitiesAllowEmpty
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Story
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavouriteRemoteDataSource
@Inject
constructor(private val favoriteApiService: FavoriteApiService) {

    suspend fun getRecentFavouriteStories(): Result<List<Story>> {
        return favoriteApiService
            .getMyFavoriteStories()
            .mapEntitiesAllowEmpty(
                getList = { response -> response.result },
                mapItem = { favouriteStoryDto ->
                    favouriteStoryDto.toDomain(RuntimeConfig.env.imageBaseUrl)
                },
            )
    }

    fun getAllFavouriteStories(pageSize: Int): Pager<Int, Story> {
        return Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                OffsetPagingSource(
                    loadPage = { offset, pageSize ->
                        val response = favoriteApiService.getMyFavoriteStories(offset = offset, pageSize = pageSize)
                        if (response is NetworkResponse.Success && response.body.hasError) {
                            Result.Error(Error.ServerError(response.body.message))
                        } else {
                            response.mapEntitiesAllowEmpty(
                                getList = { response -> response.result },
                                mapItem = { story -> story.toDomain(RuntimeConfig.env.imageBaseUrl) },
                            )
                        }
                    }
                )
            },
        )
    }

    suspend fun favPost(postId: Long): Result<Unit> {
        return favoriteApiService.favPost(postId).mapSuccessOrError()
    }

    suspend fun unFavPost(postId: Long): Result<Unit> {
        return favoriteApiService.unFavPost(postId).mapSuccessOrError()
    }
}
