package ir.vidzy.data.source.cache

import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.AvatarCategory
import ir.vidzy.domain.model.User
import javax.inject.Inject

class CachedProfileDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val userDAO: UserDAO,
    private val cacher: Cacher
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

    suspend fun saveAvatars(avatars: List<AvatarCategory>) {
        cacher.saveAvatar(avatars)
    }

    fun isLoggedIn(): Boolean {
        return vidzyPreferences.isUserLoggedIn()
    }

    suspend fun getUserProfile(): Result<User> {
        if (!vidzyPreferences.isUserLoggedIn()) {
            userDAO.removeTable()
            return Result.Error(Error.NotLoggedIn)
        }

        val user = userDAO.getUser()
        user?.let {
            return Result.Success(it.toDomain())
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }
    }

    suspend fun saveUserProfile(newName: String?, newAge: Int, newAvatar: String?): Result<User> {
        val user = userDAO.getUser()
        user?.let {
            it.nickName = newName
            it.age = newAge
            it.avatar = newAvatar
            userDAO.saveUser(user)
            return Result.Success(user.toDomain())
        } ?: kotlin.run {
            return Result.Error(Error.NotLoggedIn)
        }
    }

    fun getSupportNumber(): String {
        return vidzyPreferences.supportNumber?.let {
            it
        } ?: kotlin.run {
            ""
        }
    }

}