package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.models.response.ProfileMetaData
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.BaseDataSource
import ir.kidzyland.data.source.local.ProfileLocalDataSource
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.data.util.onResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class ProfileRemoteDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val profileLocalDataSource: ProfileLocalDataSource,
    private val profileApiService: ProfileApiService
) : BaseDataSource {

    /**
     * Send accessToken to the api and get user profile data
     *
     * @param accessToken Received from requestSSOTokenAndGetUser api
     *
     */
    suspend fun updateUserProfile(): Result<Unit> {
        return profileApiService.getUserMetaData()
            .onResponse { response ->
                response?.singleResult?.let { metaData ->
                    profileLocalDataSource.saveUserProfile(
                        newAge = metaData.age,
                        newAvatar = metaData.image,
                        isAuthorized = metaData.authorized,
                        isChild = metaData.isChild
                    )
                }
            }
            .mapSuccessOrError()
    }


    /**
     * Revoke user access token on logout
     */
    suspend fun revokeToken(): Result<Unit> {

        val accessToken = storyPreferences.userToken
        val refreshToken = storyPreferences.refreshToken

        return if (refreshToken == null) {
            profileLocalDataSource.afterLogOutWorks()
            Result.Success(Unit)
        } else {
            profileApiService.revokeToken(accessToken ?: "", refreshToken)
                .onResponse { profileLocalDataSource.afterLogOutWorks() }
                .mapSuccessOrError()
        }
    }

    suspend fun getUserMetaData(): Result<ProfileMetaData> {
        return profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.EmptyResult,
            )
    }

}
