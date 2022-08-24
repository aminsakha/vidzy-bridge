package ir.vidzy.data.source

import android.util.Log
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import ir.vidzy.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class ProfileDataSource @Inject constructor(
    private val remoteProfileDataSource: RemoteProfileDataSource,
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val vidzyPreferences: VidzyPreferences,
    private val userDAO: UserDAO
) {

    fun isLoggedIn(): Boolean {
        return vidzyPreferences.isUserLoggedIn()
    }

    suspend fun getProfile(needUpdated: Boolean): Result<User> {
        return if (needUpdated) {
            remoteProfileDataSource.getRemoteProfile()
            getUserProfile()
        } else
            getUserProfile()
    }

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?): Result<Unit> {
        return remoteProfileDataSource.updateProfile(newName, newAge, newAvatar)
    }

    suspend fun getAvatars(): Result<List<AvatarCategory>> {
        return when (val cacheResult = cachedProfileDataSource.getAvatars()) {
            is Result.Success -> {
                CoroutineScope(Dispatchers.IO).launch {
                    remoteProfileDataSource.getAvatars()
                }
                cacheResult
            }
            else -> {
                remoteProfileDataSource.getAvatars()
            }
        }
    }

    suspend fun getAvatarsListForGuest(): Result<List<Avatar>> {
        return remoteProfileDataSource.getAvatarsListForGuest()
    }

    private suspend fun getUserProfile(): Result<User> {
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


}