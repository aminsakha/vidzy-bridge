package ir.vidzy.data.source

import android.util.Log
import ir.kidzy.logger.Logger
import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.Voucher
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class SubscriptionDataSource @Inject constructor(
    private val subscriptionApiService: SubscriptionApiService,
    private val vidzyPreferences: VidzyPreferences
) {

    suspend fun getAllPlans(page: Int, pageSize: Int): Result<List<Subscription>> {
        return when (val response =
            subscriptionApiService.getAllSubscriptionPlans(page, pageSize)) {
            is NetworkResponse.Success -> {
                Logger.d(
                    "getUserSubscriptionHistory",
                    " getUserSubscriptionHistory is :${response.body.result?.size}"
                )
                response.body.result?.let {
                    return Result.Success(it.map { item -> item.toDomain() })
                } ?: run { Result.Error(Error.EmptyResult) }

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

    fun subscriptionStatusIsConfirm(): Boolean {
        if (!vidzyPreferences.isUserLoggedIn())
            return false
        return vidzyPreferences.subscriptionIsConfirm()
    }

    fun getSubscriptionTimeLeft(): Long = vidzyPreferences.subscriptionTimeEnds

    fun isZypodCollaborationSubscription(): Boolean {
        val subscriptionName = vidzyPreferences.subscriptionName
        return subscriptionName.contains("زیپاد")
    }


    fun getSubscriptionPlanPercentage(): Int {
        return vidzyPreferences.usedSubscriptionPercentage
    }

    fun setSubscriptionTimeLeft(milliSeconds: Long) {
        vidzyPreferences.subscriptionTimeEnds = milliSeconds
    }

    private fun setSubscriptionParameters(
        milliSeconds: Long,
        status: String,
        usedSubscriptionPercentage: Int,
        subscriptionPlanName: String
    ) {
        vidzyPreferences.subscriptionTimeEnds = milliSeconds
        vidzyPreferences.subscriptionStatus = status
        vidzyPreferences.usedSubscriptionPercentage = usedSubscriptionPercentage
        vidzyPreferences.subscriptionName = subscriptionPlanName
    }

    suspend fun getActiveSubscriptionPlan(): Result<Long> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = subscriptionApiService.getActiveSubscriptionPlan()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    setSubscriptionParameters(
                        it.remained,
                        it.status,
                        it.usedSubscriptionPercentage,
                        it.plan.name
                    )
//                    setSubscriptionTimeLeft(it.remained)
//                    setSubscriptionStatus(it.status)
                } ?: kotlin.run {
                    setSubscriptionParameters(0, "", 0, "")
//                    setSubscriptionTimeLeft(0)
//                    setSubscriptionStatus("")
                }
                Result.Success(getSubscriptionTimeLeft())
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

    suspend fun getLastActiveSubscriptionOfUser(): Result<Long> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = subscriptionApiService.getActiveSubscriptionPlan()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    Result.Success(it.remained)
                } ?: kotlin.run {
                    Result.Success(0)
                }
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

    suspend fun getActiveSubscriptionOfUserInfo(): Result<PurchasedSubscription> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = subscriptionApiService.getActiveSubscriptionPlan()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    setSubscriptionParameters(
                        it.remained,
                        it.status,
                        it.usedSubscriptionPercentage,
                        it.plan.name
                    )
                    Result.Success(it.toDomain())
                } ?: kotlin.run {
                    Result.Error(Error.Unknown)
                }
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


    suspend fun checkVoucher(voucherHash: String): Result<Voucher> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)


        return when (val response =
            subscriptionApiService.checkVoucher(voucherHash)) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    vidzyPreferences.voucherHash = it.hash
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.NotFound)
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

    suspend fun requestPlans(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean
    ): Result<SubscriptionRequest> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        val voucher = arrayOf(voucherHash)
        return when (val response = subscriptionApiService.requestSubscriptionPlans(
            planId,
            redirectUri,
            sendLinkToParent,
            voucher
        )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    return Result.Success(it.toDomain())
                }
                Result.Error(Error.Unknown)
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


    private suspend fun requestFreePlans(subscription: Subscription): Boolean {
        return when (val response = requestPlans(subscription.id, "", "", false)) {
            is Result.Success -> {
                true
            }

            else -> {
                Log.d("FreeSubscriptionPlan", " requestFreePlans   : ${response.toString()} ")
                false
            }
        }
    }

    suspend fun activeFreeSubscriptionPlan(): Result<Boolean> {
        return when (val response = getAllPlans(0, 100)) {
            is Result.Success -> {
                response.data.let {
                    Logger.d(" subscriptionList is received  !!  ")
                    val subscriptionList: List<Subscription> = it
                    for (subscription in subscriptionList) {
                        Logger.d("subscription price is : ${subscription.price} ")
                        if (subscription.price == 0) {
                            return if (requestFreePlans(subscription)) {
                                Logger.d(" free subscription is bought ! ")
                                getActiveSubscriptionPlan()
                                Result.Success(true)
                            } else {
                                Logger.d(" buying free subscription is failed ! ")
                                Result.Success(false)
                            }
                        }
                    }
                }
                Result.Success(false)
            }

            else -> {
                Result.Success(false)
            }
        }
    }


    suspend fun validateBazarPaymentAndActivatePodSubscription(
        id: Long,
        cafeBazarProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ): Result<Boolean> {

        val vouchers = vidzyPreferences.voucherHash?.let {
            it
        } ?: kotlin.run {
            ""
        }
        val voucher: Array<String?> = arrayOf(vouchers)

        return when (val response =
            subscriptionApiService.validateBazarPaymentAndActivatePodSubscription(
                id,
                cafeBazarProductId,
                purchaseToken,
                voucher
            )) {
            is NetworkResponse.Success -> {
                resetVoucherPref()
                vidzyPreferences.userEndSubscriptionDialogShowed = false
                setSubscriptionTimeLeft(remainedTime)
                Logger.d("remained Time is :  $remainedTime")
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


    suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ): Result<Boolean> {

        return when (val response =
            subscriptionApiService.validateMyketPaymentAndActivatePodSubscription(
                id,
                myketProductId,
                purchaseToken
            )) {
            is NetworkResponse.Success -> {
                resetVoucherPref()
                setSubscriptionTimeLeft(remainedTime)
                Logger.d("remained Time is :  $remainedTime")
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

    suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String? {
        val vouchers = arrayOf(voucher)
        return when (val result =
            subscriptionApiService.getBazaarJWT(subscriptionPlanId, bazarProductId, vouchers)) {
            is NetworkResponse.Success -> {
                result.body.singleResult!!
            }

            else -> {
                null
            }
        }
    }

    fun getVoucher(): String? {
        return vidzyPreferences.voucherHash
    }

    fun resetVoucherPref() {
        vidzyPreferences.voucherHash = ""
    }

    suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        return when (val response = subscriptionApiService.checkUserUsageSubscriptionStatus()) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    val isEndDialogShowedBefore = vidzyPreferences.userEndSubscriptionDialogShowed
                    if (it.isCandidForPurchase && !isEndDialogShowedBefore)
                        vidzyPreferences.userEndSubscriptionDialogShowed = true

                    Result.Success(it.toDomain(isEndDialogShowedBefore))
                } ?: kotlin.run {
                    Result.Error(Error.Unknown)
                }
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

    fun isUserLogIn(): Boolean {
        return vidzyPreferences.isUserLoggedIn()
    }

    /**
     * purchase History
     */

    suspend fun getUserSubscriptionHistory(): Result<List<PurchaseHistory>> {
        return when (val response = subscriptionApiService.getUserSubscriptionHistory()) {
            is NetworkResponse.Success -> {

                val histories = response.body.result
                if (histories.isNullOrEmpty()) return Result.Error(Error.EmptyResult)

                Result.Success(histories.map { item -> item.toDomain() })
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

    /**
     * zypod collaboration
     */

    private fun checkNeedFamilyZypodCollaboration() {
        val lastSavedTime = vidzyPreferences.lastFamilyCheckTimeForZypodCollaboration
        Logger.d(
            "checkNeedFamilyZypodCollaboration",
            "lastSavedTime days : $lastSavedTime"
        )
        val currentTime = System.currentTimeMillis()
        val days = TimeUnit.DAYS.convert(currentTime - lastSavedTime, TimeUnit.MILLISECONDS)
        Logger.d(
            "checkNeedFamilyZypodCollaboration",
            "currentTime days : $currentTime"
        )
        Logger.d(
            "checkNeedFamilyZypodCollaboration",
            "checkNeedFamilyZypodCollaboration days : $days"
        )
        if (days > 0) vidzyPreferences.needFamilyCheckedForZypodCollaboration = true
    }

    suspend fun checkAndActiveZypodCollaborationSubscription(): Result<Boolean> {
        checkNeedFamilyZypodCollaboration()
        val needFamilyCheck = vidzyPreferences.needFamilyCheckedForZypodCollaboration
        return when (val response =
            subscriptionApiService.checkAndActiveZypodCollaborationSubscription(
                needFamilyCheck
            )) {
            is NetworkResponse.Success -> {
                response.body.singleResult?.let {
                    if (needFamilyCheck) {
                        vidzyPreferences.needFamilyCheckedForZypodCollaboration = false
                        vidzyPreferences.lastFamilyCheckTimeForZypodCollaboration =
                            System.currentTimeMillis()
                    }
                    Result.Success(it)
                } ?: kotlin.run {
                    Result.Error(Error.NotFound)
                }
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


    fun getCachedSubscriptionStatus(): Result<PurchasedSubscription> {
        if (!vidzyPreferences.isUserLoggedIn())
            return Result.Error(Error.NotLoggedIn)

        // TODO: temporary , must be replace with room
        val isConfirm = vidzyPreferences.subscriptionIsConfirm()
        val name = vidzyPreferences.subscriptionName
        val remainedTimeMillis = vidzyPreferences.subscriptionTimeEnds - System.currentTimeMillis()

        if (!isConfirm || name.isEmpty() || remainedTimeMillis < 1)
            return Result.Error(Error.EmptyResult)

        return Result.Success(PurchasedSubscription(isConfirm, remainedTimeMillis, name))
    }

}

