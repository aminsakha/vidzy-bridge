package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IFavouriteRepository
import javax.inject.Inject


class FavouriteRepositoryUseCases @Inject constructor(private val iFavouriteRepository: IFavouriteRepository) {


    /**
     * Server
     */

    suspend fun getFavourites() =
        iFavouriteRepository.getFavourites()

    suspend fun favPost(postId: Long) = iFavouriteRepository.favPost(postId)

    suspend fun unFavPost(postId: Long) = iFavouriteRepository.unFavPost(postId)


    /**
     * Room
     */
    suspend fun insertFav(postId: Long) = iFavouriteRepository.insertFav(postId)

    suspend fun deleteFav(postId: Long) = iFavouriteRepository.deleteFav(postId)

    suspend fun insertAllFav(postIds: List<Long>) = iFavouriteRepository.insertAllFav(postIds)

    suspend fun getAllFavFromDb() = iFavouriteRepository.getAllFavFromDb()

    suspend fun deleteAllFav() = iFavouriteRepository.deleteAllFav()

    suspend fun isFav(postId: Long) = iFavouriteRepository.isFav(postId)




}