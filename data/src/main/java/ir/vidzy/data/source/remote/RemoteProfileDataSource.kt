package ir.vidzy.data.source.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.BaseDataSource
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService
) : BaseDataSource() {

    suspend fun updateUserProfile(): Result<Unit> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    cachedProfileDataSource.saveUserProfile(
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

    suspend fun getAuthorizedChildren(): Result<List<User>> {
        val parentAccessToken =
            getParentTokenData(vidzyPreferences.parentRefreshToken!!)?.accessToken
                ?: return Result.Error(Error.NotLoggedIn)

        return when (val response = profileApiService.getAuthorizedChildren(
            accessToken = parentAccessToken
        )) {
            is NetworkResponse.Success -> {
                response.body.result?.let { children ->
                    // return children to choose one of them
                    Result.Success(children.map { item -> item.toDomain(isCached = false) })
                } ?: run {
                    Result.Error(Error.EmptyResult)
                }
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


}