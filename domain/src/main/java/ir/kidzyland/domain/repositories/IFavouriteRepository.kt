package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.models.StoryInfo
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory

interface IFavouriteRepository {

    /**
     * Server
     */
    suspend fun getFavourites(): Result<List<SingleStory>>

    suspend fun favPost(postId: Long): Result<Unit>

    suspend fun unFavPost(postId: Long): Result<Unit>

    /**
     * Room
     */

    suspend fun insertFav(postId: Long)

    suspend fun deleteFav(postId: Long)

    suspend fun insertAllFav(postIds: List<Long>)

    suspend fun getAllFavFromDb(): List<Long>

    suspend fun deleteAllFav()

    suspend fun isFav (postId: Long) : Boolean




}