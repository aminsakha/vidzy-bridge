package ir.vidzy.data.source

import ir.vidzy.data.api.WalletApiService
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject

class WalletDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val walletApiService: WalletApiService
) {


    suspend fun updateWallet() : Result<Int> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = walletApiService.updateWallet()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it)
                } ?: kotlin.run {
                    return Result.Success(0)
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

    suspend fun purchaseByWallet(invoiceId: Long) : Result<Boolean> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = walletApiService.purchaseByWallet(invoiceId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it)
                } ?: kotlin.run {
                    return Result.Success(false)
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