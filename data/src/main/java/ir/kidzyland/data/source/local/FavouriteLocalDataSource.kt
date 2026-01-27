package ir.kidzyland.data.source.local

import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.models.entity.FavEntity
import javax.inject.Inject

class FavouriteLocalDataSource @Inject constructor(
    private val favDAO: FavDAO
) {

    suspend fun insertFav(postId: Long) {
        favDAO.insert(FavEntity(postId))
    }

    suspend fun insertAllFav(postIds: List<Long>) {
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
}
