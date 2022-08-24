package ir.vidzy.data.source

import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource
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
) {

    fun isLoggedIn(): Boolean {
        return remoteProfileDataSource.isLoggedIn()
    }

    suspend fun getProfile(): Result<User> {
        return remoteProfileDataSource.getUserProfile()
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

    suspend fun getRemoteProfile(): Result<User>{
        return remoteProfileDataSource.getRemoteProfile()
    }


}