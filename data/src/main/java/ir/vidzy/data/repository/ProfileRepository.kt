package ir.vidzy.data.repository

import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val remoteProfileDataSource: RemoteProfileDataSource,
    private val cachedProfileDataSource: CachedProfileDataSource
) : IProfileRepository {


    override fun isLoggedIn(): Boolean {
        return cachedProfileDataSource.isLoggedIn()
    }

    override fun getUserProfile(): Flow<User?> = cachedProfileDataSource.getChildProfile()

    override suspend fun updateUserProfile(): Result<Unit> =
        remoteProfileDataSource.updateUserProfile()

    override fun getSavedMobileNumber() = remoteProfileDataSource.getSavedMobileNumber()

    override fun getSupportNumber(): String = cachedProfileDataSource.getSupportNumber()

    override suspend fun getAuthorizedChildren(): Result<List<User>> {
        return remoteProfileDataSource.getAuthorizedChildren()
    }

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