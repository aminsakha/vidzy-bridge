package ir.vidzy.data.source

import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class FavouriteDataSource @Inject constructor(
    private val videoApiService: VideoApiService,
    private val favDAO: FavDAO,
    private val vidzyPreferences: VidzyPreferences
) {


    /**
     * Fav & unFave
     */
    suspend fun getFavouriteVideos(page: Int, pageSize: Int): Result<List<Video>> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response =
            videoApiService.getFavourites(calculateOffsetFromPageNum(page, pageSize), pageSize)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    if (it.isNotEmpty())
                        return Result.Success(it.map { item -> item.toDomain() })
                }
                Result.Error(Error.EmptyResult)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (videoApiService.addToFavourites(entityId, postId)) {
            is NetworkResponse.Success -> {
                insertFav(postId)
                Result.Success(Unit)
            }

            else -> Result.Error(Error.Unknown)
        }
    }

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (videoApiService.removeFromFavourites(entityId, postId)) {
            is NetworkResponse.Success -> {
                deleteFav(postId)
                Result.Success(Unit)
            }

            else -> Result.Error(Error.Unknown)
        }
    }


    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }

    fun getFavouritesFromServerAndSaveInDb() {
        CoroutineScope(Dispatchers.IO).launch {
            when (val response = getFavouriteVideos(page = 1, pageSize = 100)) {
                is Result.Success -> {
                    val faves = response.data.map {
                        it.postId
                    }
                    insertAllFav(faves)
                }

                is Result.Error -> Result.Error(Error.Unknown)
            }
        }
    }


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

    suspend fun getAllFavFromDb(): List<Long>? {
        return favDAO.getAll()?.map { it.postId }
    }

    suspend fun isFav(postId: Long): Boolean {
        return favDAO.isFav(postId)
    }

    suspend fun deleteAll() {
        favDAO.removeAll()
    }


}