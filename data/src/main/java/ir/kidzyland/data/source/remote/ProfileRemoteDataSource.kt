package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.models.response.ProfileMetaDataDTO
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRemoteDataSource @Inject constructor(
    private val profileApiService: ProfileApiService
) {

    /**
     * Revoke user access token on logout
     */
    suspend fun revokeToken(
        accessToken: String?,
        refreshToken: String,
    ): Result<Unit> {
        return profileApiService.revokeToken(accessToken ?: "", refreshToken)
            .mapSuccessOrError()

    }

    suspend fun getUserMetaData(): Result<ProfileMetaDataDTO> {
        return profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.EmptyResult,
            )
    }

}
