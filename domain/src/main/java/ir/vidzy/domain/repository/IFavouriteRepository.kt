package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video

interface IFavouriteRepository {

    /**
     * Fav and unFav
     */

    suspend fun getFavourites(pageNum: Int, pageSize: Int): Result<List<Video>>

    suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit>

    suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit>

    fun getFavouritesFromServerAndSaveInDb ()

    /**
     * Room database
     */

    suspend fun insertFav(postId: Long)

    suspend fun deleteFav(postId: Long)

    suspend fun insertAllFav(postIds: List<Long>)

    suspend fun getAllFavFromDb(): List<Long>?

    suspend fun isFav (postId: Long) : Boolean

    suspend fun deleteAllFav()

}