package ir.vidzy.data.datasource

import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.extension.getResultOrNull
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import javax.inject.Inject

open class BaseDataSource {

    /**
     * parent refresh token
     */
    @Inject
    lateinit var authApiService: AuthApiService

    @Inject
    lateinit var preferences: VidzyPreferences

    private suspend fun getParentIdToken(parentRefreshToken: String): Result<RefreshTokenResponseDto> =
        authApiService.refreshToken(parentRefreshToken)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )

    suspend fun getParentTokenData(): RefreshTokenResponseDto? {
        val parentRefreshToken = preferences.parentRefreshToken ?: return null
        return getParentIdToken(parentRefreshToken).getResultOrNull()
    }
}