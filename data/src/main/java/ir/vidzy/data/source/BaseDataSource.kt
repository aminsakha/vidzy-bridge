package ir.vidzy.data.source

import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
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

    fun userNotLoggedIn() = !preferences.isUserLoggedIn()

    private suspend fun getParentIdToken(parentRefreshToken: String): Result<RefreshTokenResponseDto> {
        return when (val response = authApiService.refreshToken(parentRefreshToken)) {
            is NetworkResponse.Success -> {
                Result.Success(response.body.singleResult!!)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }

        }
    }

    suspend fun getParentTokenData(): RefreshTokenResponseDto? {
        val parentRefreshToken = preferences.parentRefreshToken ?: return null
        return when (val idTokenResult = getParentIdToken(parentRefreshToken)) {
            is Result.Success -> idTokenResult.data
            is Result.Error -> null
        }
    }


    protected fun calculateOffsetFromPageNum(page: Int, pageSize: Int): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }
}