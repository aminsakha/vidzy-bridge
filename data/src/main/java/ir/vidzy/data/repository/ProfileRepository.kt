package ir.vidzy.data.repository

import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val remoteProfileDataSource: RemoteProfileDataSource,
    private val cachedProfileDataSource: CachedProfileDataSource
) :
    IProfileRepository {


    override fun isLoggedIn(): Boolean {
        return cachedProfileDataSource.isLoggedIn()
    }


    override fun getUserProfile(needUpdated: Boolean): Flow<Result<User>> = flow {
        val cachedData = cachedProfileDataSource.getChildProfile()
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