package ir.vidzy.data.source

import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject

open class BaseDataSource {

    /**
     * parent refresh token
     */
    @Inject
    lateinit var authApiService: AuthApiService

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

    suspend fun getParentTokenData(parentRefreshToken: String): RefreshTokenResponseDto? =
        when (val idTokenResult = getParentIdToken(parentRefreshToken)) {
            is Result.Success -> idTokenResult.data
            is Result.Error -> null
        }

    fun <T : Any> handleError(response: GenericResponse<T>) = when (response) {
        is NetworkResponse.ApiError -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
        is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
        is NetworkResponse.SuccessWithOutBody -> Result.Error(Error.EmptyResult)
        else -> Result.Error(Error.Unknown)
    }

    protected fun calculateOffsetFromPageNum(page: Int, pageSize: Int): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }
}