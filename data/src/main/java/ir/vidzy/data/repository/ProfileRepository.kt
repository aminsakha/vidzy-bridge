package ir.vidzy.data.repository

import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val remoteProfileDataSource: RemoteProfileDataSource,
    private val cachedProfileDataSource: CachedProfileDataSource
) :
    IProfileRepository {
    override fun isLoggedIn(): Boolean {
        return cachedProfileDataSource.isLoggedIn()
    }

    override fun getProfile(needUpdated: Boolean): Flow<Result<User>> = flow {
        val cachedData = cachedProfileDataSource.getUserProfile()
        emit(cachedData)
        if (needUpdated) {
            if (isLoggedIn()) {
                val remoteData = remoteProfileDataSource.getUserProfile()
                emit(remoteData)
            } else {
                emit(Result.Error(Error.NotLoggedIn))
            }
        }
    }


    override suspend fun updateProfile(
        newName: String,
        newAge: Int,
        newAvatar: String?
    ): Result<Unit> {
        return remoteProfileDataSource.updateProfile(newName, newAge, newAvatar)
    }

    override suspend fun getAvatars(): Result<List<AvatarCategory>> {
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

    override suspend fun getAvatarsForLogin(): Result<List<Avatar>> {
        return remoteProfileDataSource.getAvatarsListForGuest()
    }

    override fun getSavedMobileNumber() = remoteProfileDataSource.getSavedMobileNumber()
    override fun getSupportNumber(): String = cachedProfileDataSource.getSupportNumber()

    /**
     * setting
     */
    override fun settingIconIsClicked(): Boolean {
        return remoteProfileDataSource.settingIconIsClicked()
    }

    override fun setSettingIconIsClicked() {
        remoteProfileDataSource.setSettingIconIsClicked()
    }


}