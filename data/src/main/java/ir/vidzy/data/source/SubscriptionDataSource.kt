package ir.vidzy.data.source

import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.Voucher
import javax.inject.Inject

class SubscriptionDataSource @Inject constructor(
    private val subscriptionApiService: SubscriptionApiService,
    private val vidzyPreferences: VidzyPreferences
) {

    suspend fun getAllPlans(page: Int, pageSize: Int) : Result<List<Subscription>> {
        return when(val response = subscriptionApiService.getAllSubscriptionPlans(page, pageSize)) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.map {item -> item.toDomain()})
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun getSubscriptionTimeLeft() : Long = vidzyPreferences.subscriptionTimeEnds

    fun setSubscriptionTimeLeft(milliSeconds : Long) {
        vidzyPreferences.subscriptionTimeEnds = milliSeconds
    }

    suspend fun getActiveSubscriptionPlan() : Result<Long> {
        return when(val response = subscriptionApiService.getActiveSubscriptionPlan()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    setSubscriptionTimeLeft(it.remained)
                    return Result.Success(getSubscriptionTimeLeft())
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun checkVoucher(voucherHash: String) :Result<Voucher> {
        return when(val response = subscriptionApiService.checkVoucher(voucherHash)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.NotFound)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun requestPlans(planId: Long, voucherHash: String?, redirectUri: String) : Result<SubscriptionRequest> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when(val response = subscriptionApiService.requestSubscriptionPlans(planId, redirectUri, voucherHash)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    suspend fun getCreditWithSign() : Result<Long> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when(val response = subscriptionApiService.getCreditWithSign()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it)
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun payInvoiceByCreditWithSign(invoiceId : Long) : Result<Boolean> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when(val response = subscriptionApiService.payInvoiceByCreditWithSign(invoiceId)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it)
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getErrorMessage()))
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


}