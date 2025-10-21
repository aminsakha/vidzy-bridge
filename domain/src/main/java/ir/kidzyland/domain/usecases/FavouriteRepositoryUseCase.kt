package ir.kidzyland.domain.usecases

import androidx.paging.PagingData
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IFavouriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class FavouriteRepositoryUseCases @Inject constructor(private val iFavouriteRepository: IFavouriteRepository) {


    /**
     * Server
     */

    suspend fun getFavourites() =
        iFavouriteRepository.getFavourites()

    suspend fun favPost(postId: Long) = iFavouriteRepository.favPost(postId)

    suspend fun unFavPost(postId: Long) = iFavouriteRepository.unFavPost(postId)

    suspend fun getAllFavouritesStories(
        pageSize: Int = 20
    ): Flow<PagingData<SingleStory>> = iFavouriteRepository.getAllFavouritesStories(pageSize)


    /**
     * Room
     */
    suspend fun insertFav(postId: Long) = iFavouriteRepository.insertFav(postId)

    suspend fun deleteFav(postId: Long) = iFavouriteRepository.deleteFav(postId)

    suspend fun deleteAllFav() = iFavouriteRepository.deleteAllFav()

    suspend fun isFav(postId: Long) = iFavouriteRepository.isFav(postId)




}