package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IFavouriteRepository
import javax.inject.Inject

class FavouriteRepositoryUseCase @Inject constructor(private val iFavouriteRepository: IFavouriteRepository) {

    /**
     * Fav and unFav
     */

    suspend fun getFavourites(pageNum: Int, pageSize: Int = 30) =
        iFavouriteRepository.getFavourites(pageNum, pageSize)

    suspend fun addToFavourites(entityId: Long, postId: Long) =
        iFavouriteRepository.addToFavourites(entityId, postId)

    suspend fun removeFromFavourites(entityId: Long, postId: Long) =
        iFavouriteRepository.removeFromFavourites(entityId, postId)

    fun getFavouritesFromServerAndSaveInDb () = iFavouriteRepository.getFavouritesFromServerAndSaveInDb()

    /**
     * Room database
     */

    suspend fun insertFav(postId: Long) = iFavouriteRepository.insertFav(postId)

    suspend fun deleteFav(postId: Long) = iFavouriteRepository.deleteFav(postId)

    suspend fun insertAllFav(postIds: List<Long>) = iFavouriteRepository.insertAllFav(postIds)

    suspend fun getAllFavFromDb() = iFavouriteRepository.getAllFavFromDb()

    suspend fun isFav(postId: Long) = iFavouriteRepository.isFav(postId)

    suspend fun deleteAllFav() = iFavouriteRepository.deleteAllFav()


}