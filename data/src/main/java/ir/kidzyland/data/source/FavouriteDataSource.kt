package ir.kidzyland.data.source

import ir.kidzyland.data.api.PostApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.entity.FavEntity
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavouriteDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val postApiService: PostApiService,
    private val storyApiService: StoryApiService,
    private val favDAO: FavDAO
) {

    /**
     * Favourite dao function implementation
     */
    suspend fun insertFav(postId: Long) {
        favDAO.insert(FavEntity(postId))
    }

    suspend fun insertAllFav(postIds: List<Long>) {
        favDAO.insertAll(postIds.map { FavEntity(it) })
    }

    suspend fun deleteFav(postId: Long) {
        favDAO.remove(postId)
    }

    suspend fun getAllFavFromDb(): List<Long> {
        return favDAO.getAll().map { it.postId }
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
        return when (val response = storyApiService.getMyFavoriteStories()) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    if (it.isNotEmpty())
                        return Result.Success(it.map { item -> item.toDomain() })
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }

        }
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

        return when (val response =
            postApiService.favPost(postId)) {
            is NetworkResponse.Success -> {
                Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun unFavPost(postId: Long): Result<Unit> {
        if (!storyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response =
            postApiService.unFavPost(postId)) {
            is NetworkResponse.Success -> {
                Result.Success(Unit)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

}