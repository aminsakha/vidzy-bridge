package ir.kidzyland.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.kidzyland.data.api.PostApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.entity.FavEntity
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.paging.AllFavouritesStoriesPagingSource
import ir.kidzyland.data.source.paging.ErrorPagingSource
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavouriteDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val postApiService: PostApiService,
    private val storyApiService: StoryApiService,
    private val favDAO: FavDAO
) : BaseDataSource {

    private fun isUserLoggedIn() = storyPreferences.isUserLoggedIn()

    /**
     * Favourite dao function implementation
     */
    suspend fun insertFav(postId: Long) {
        favDAO.insert(FavEntity(postId))
    }

    private suspend fun insertAllFav(postIds: List<Long>) {
        favDAO.insertAll(postIds.map { FavEntity(it) })
    }

    suspend fun deleteFav(postId: Long) {
        favDAO.remove(postId)
    }

    suspend fun isFav(postId: Long): Boolean {
        return favDAO.isFav(postId)
    }


    suspend fun deleteAll() {
        favDAO.removeAll()
    }

    fun getFavouritesFromServerAndSaveInDb() {
        CoroutineScope(Dispatchers.IO).launch {
            when (val response = getFavStories()) {
                is Result.Success -> {
                    val faves = response.data.map {
                        it.id
                    }
                    insertAllFav(faves)
                }

                is Result.Error -> Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun getFavStories(): Result<List<SingleStory>> {
        return storyApiService.getMyFavoriteStories().mapEntitiesOrError(
            onSuccess = {
                it.result ?: emptyList()
            },
            toDomain = {
                it.toDomain()
            }

        )
    }


    /**
     * paging favourites stories
     */
    suspend fun getAllFavouritesStories(
        pageSize: Int,
    ): Pager<Int, SingleStory> {
        if (!isUserLoggedIn())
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
                    api = storyApiService
                )
            }
        )
    }

    /**
     * Add a post to favourites
     *
     * @param postId post id
     *
     */
    suspend fun favPost(postId: Long): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return postApiService.favPost(postId).mapSuccessOrError {
            // Ignore
        }
    }


    suspend fun unFavPost(postId: Long): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)
        return postApiService.unFavPost(postId).mapSuccessOrError {
            // Ignore
        }
    }

}