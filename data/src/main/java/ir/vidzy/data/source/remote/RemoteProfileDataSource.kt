package ir.vidzy.data.source.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService
) {


    suspend fun getUserProfile(): Result<User> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return cachedProfileDataSource.saveUserProfile(
                        it.name,
                        it.age,
                        it.image,
                        it.authorized,
                        it.isChild
                    )
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    fun getSavedMobileNumber(): String? = vidzyPreferences.userPhoneNumber

    fun settingIconIsClicked(): Boolean = vidzyPreferences.settingIconIsClicked

    fun setSettingIconIsClicked() {
        vidzyPreferences.settingIconIsClicked = true
    }


}