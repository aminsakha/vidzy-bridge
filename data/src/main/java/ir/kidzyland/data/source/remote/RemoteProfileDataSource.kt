package ir.kidzyland.data.source.remote

import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService,
    private val storyPreferences: StoryPreferences
) {

    /**
     * Send accessToken to the api and get user profile data
     *
     * @param accessToken Received from requestSSOTokenAndGetUser api
     *
     */
    suspend fun getUserProfile(): Result<User> {
        return when (val response = profileApiService.getUserMetaData()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return cachedProfileDataSource.saveUserProfile(
                        it.age,
                        it.image,
                        it.authorized,
                        it.isChild
                    )
                }
                Result.Error(Error.Unknown)
            }

            is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
            is NetworkResponse.AuthenticationError -> Result.Error(Error.TokenExpired)
            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }


    /**
     * Revoke user access token on logout
     */
    suspend fun revokeToken(): Result<Unit> {

        // DO NOT REVOKE TESTER REFRESH TOKEN
        if (storyPreferences.refreshToken!! == BuildConfig.TESTER_REFRESH_TOKEN) {
            cachedProfileDataSource.afterLogOutWorks()
            return Result.Success(Unit)
        }

        val accessToken = storyPreferences.userToken
        val refreshToken = storyPreferences.refreshToken

        refreshToken?.let {
            return when (val response =
                profileApiService.revokeToken(accessToken ?: "", refreshToken)) {
                is NetworkResponse.Success -> {
                    cachedProfileDataSource.afterLogOutWorks()
                    return Result.Success(Unit)
                }

                is NetworkResponse.ApiError -> {
                    Result.Error(Error.ServerError(response.body.getErrorMessage()))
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
        } ?: run {
            cachedProfileDataSource.afterLogOutWorks()
            return Result.Success(Unit)
        }
    }

}