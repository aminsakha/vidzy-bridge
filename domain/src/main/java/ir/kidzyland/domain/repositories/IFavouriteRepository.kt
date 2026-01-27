package ir.kidzyland.domain.repositories

import androidx.paging.PagingData
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import kotlinx.coroutines.flow.Flow

interface IFavouriteRepository {

    suspend fun getFavourites(): Result<List<SingleStory>>

    suspend fun favPost(postId: Long): Result<Unit>

    suspend fun unFavPost(postId: Long): Result<Unit>

    suspend fun getAllFavouritesStories(pageSize: Int): Flow<PagingData<SingleStory>>

    suspend fun insertFav(postId: Long)

    suspend fun deleteFav(postId: Long)

    suspend fun deleteAllFav()

    suspend fun isFav(postId: Long): Boolean

}
