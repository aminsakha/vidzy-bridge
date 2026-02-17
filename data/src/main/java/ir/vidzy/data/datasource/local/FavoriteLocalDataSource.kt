package ir.vidzy.data.datasource.local

import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.model.entity.FavEntity
import ir.vidzy.data.preferences.VidzyPreferences
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoriteLocalDataSource @Inject constructor(
    private val favDAO: FavDAO,
    private val preferences: VidzyPreferences
) {

    fun userNotLoggedIn() = preferences.userNotLoggedIn()

    suspend fun insertFav(postId: Long) {
        favDAO.insert(FavEntity(postId))
    }

    fun insertAllFav(postIds: List<Long>) {
        favDAO.insertAll(postIds.map { FavEntity(it) })
    }

    suspend fun deleteFav(postId: Long) {
        favDAO.remove(postId)
    }

    suspend fun isFav(postId: Long): Boolean {
        return favDAO.isFav(postId)
    }
}
