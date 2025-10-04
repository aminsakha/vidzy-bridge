package ir.kidzyland.data.source.cache

import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(
    private val cacher: Cacher,
    private val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO
) {

    suspend fun getAvatars(): Result<List<AvatarCategory>> {
        if (cacher.avatarsCacheExists()) {
            val items = cacher.getAvatars()
            items?.let {
                return Result.Success(it)
            }
        }
        return Result.Error(Error.NoCache)
    }

    suspend fun getUserProfile(): Result<User> {
        if (!storyPreferences.isUserLoggedIn()) {
            userDAO.removeTable()
            return Result.Error(Error.NotLoggedIn)
        }

        val user = userDAO.getUser()
        user?.let {
            return Result.Success(it.toDomain(isCached = true))
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }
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

    suspend fun saveAvatars(avatars: List<AvatarCategory>) {
        cacher.saveAvatar(avatars)
    }

}