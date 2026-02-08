package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video

interface IFavoriteRepository {

    suspend fun getFavouritesFromServerAndSaveInDb()

    suspend fun getFavorites(pageNum: Int, pageSize: Int): Result<List<Video>>

    suspend fun addToFavorites(entityId: Long, postId: Long): Result<Unit>

    suspend fun removeFromFavorites(entityId: Long, postId: Long): Result<Unit>

    suspend fun isFav (postId: Long) : Boolean
}