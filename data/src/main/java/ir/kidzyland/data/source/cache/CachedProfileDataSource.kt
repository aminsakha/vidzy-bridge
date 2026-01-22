package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.BaseDataSource
import ir.kidzyland.data.source.requireLogin
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO
): BaseDataSource {

    fun getUserProfile(): Flow<User?> = userDAO.getUser().map { it?.toDomain(true) }

    suspend fun saveUserProfile(
        newAge: Int,
        newAvatar: String?,
        isAuthorized: Boolean,
        isChild: Boolean
    ) {
        var user: UserEntity? = null
        userDAO.getUser().collect {
            user = it
        }
        user?.let {
            it.age = newAge
            it.image = newAvatar
            it.isAuthorized = isAuthorized
            it.isChild = isChild
            userDAO.saveUser(it)
        }
    }

    suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        storyPreferences.clearAll()
    }

}