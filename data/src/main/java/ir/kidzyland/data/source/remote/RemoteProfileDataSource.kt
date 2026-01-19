package ir.kidzyland.data.source.remote

import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.BaseDataSource
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService
) : BaseDataSource {

    /**
     * Send accessToken to the api and get user profile data
     *
     * @param accessToken Received from requestSSOTokenAndGetUser api
     *
     */
    suspend fun getUserProfile(): Result<User> {
        return profileApiService.getUserMetaData().mapEntityOrError(
            onSuccess = { it.singleResult },
            toDomain = { metaData ->
                val result = cachedProfileDataSource.saveUserProfile(
                    newAge = metaData.age,
                    newAvatar = metaData.image,
                    isAuthorized = metaData.authorized,
                    isChild = metaData.isChild
                )
                (result as? Result.Success<*>)?.let {
                    result.data as? User
                }
            },
            defaultError = Error.Unknown,
        )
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

        return if (refreshToken == null) {
            cachedProfileDataSource.afterLogOutWorks()
            Result.Success(Unit)
        } else {
            profileApiService.revokeToken(accessToken ?: "", refreshToken)
                .mapSuccessOrError(onSuccessData = {
                    cachedProfileDataSource.afterLogOutWorks()
                })
        }
    }
}
