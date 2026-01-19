package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.BaseDataSource
import ir.kidzyland.data.source.requireLogin
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO,
    private val cacher: Cacher
) : BaseDataSource {

    suspend fun getUserProfile(): Result<User> {
        val result = requireLogin {
            userDAO.getUser()?.let {
                Result.Success(it.toDomain(isCached = true))
            } ?: run {
                Result.Error(Error.NotLoggedIn)
            }
        }

        if (result is Result.Error) {
            if (result.error == Error.NotLoggedIn) {
                userDAO.removeTable()
            }
        }
        return result
    }

    suspend fun saveUserProfile(
        newAge: Int,
        newAvatar: String?,
        isAuthorized: Boolean,
        isChild: Boolean
    ): Result<User> {
        val user = userDAO.getUser()
        user?.let {
            it.age = newAge
            it.image = newAvatar
            it.isAuthorized = isAuthorized
            it.isChild = isChild
            userDAO.saveUser(user)
            return Result.Success(user.toDomain(false))
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }
    }


    suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        storyPreferences.clearAll()
        cacher.clearDiskCache()
    }

}