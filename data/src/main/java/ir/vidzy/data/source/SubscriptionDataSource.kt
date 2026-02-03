package ir.vidzy.data.source

import android.util.Log
import ir.kidzy.logger.Logger
import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.extension.getOrNull
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapEntityOrNull
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.Voucher
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class SubscriptionDataSource @Inject constructor(
    private val subscriptionApiService: SubscriptionApiService
) : BaseDataSource() {

    suspend fun getAllPlans(page: Int, pageSize: Int): Result<List<Subscription>> =
        subscriptionApiService.getAllSubscriptionPlans(page, pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() }
            )

    fun subscriptionStatusIsConfirm(): Boolean {
        if (!preferences.isUserLoggedIn())
            return false
        return preferences.subscriptionIsConfirm()
    }

    fun getSubscriptionTimeLeft(): Long = preferences.subscriptionTimeEnds

    fun isZypodCollaborationSubscription(): Boolean {
        val subscriptionName = preferences.subscriptionName
        return subscriptionName.contains("زیپاد")
    }


    fun getSubscriptionPlanPercentage(): Int {
        return preferences.usedSubscriptionPercentage
    }

    fun setSubscriptionTimeLeft(milliSeconds: Long) {
        preferences.subscriptionTimeEnds = milliSeconds
    }

    private fun setSubscriptionParameters(
        milliSeconds: Long,
        status: String,
        usedSubscriptionPercentage: Int,
        subscriptionPlanName: String
    ) {
        preferences.subscriptionTimeEnds = milliSeconds
        preferences.subscriptionStatus = status
        preferences.usedSubscriptionPercentage = usedSubscriptionPercentage
        preferences.subscriptionName = subscriptionPlanName
    }

    suspend fun getActiveSubscriptionPlan(): Result<Long> =
        requireLogin(::userNotLoggedIn) {
            subscriptionApiService.getActiveSubscriptionPlan()
                .mapEntityOrNull(
                    getOne = { it.singleResult },
                    mapOne = {
                        it?.let {
                            setSubscriptionParameters(
                                it.remained,
                                it.status,
                                it.usedSubscriptionPercentage,
                                it.plan.name
                            )
                        } ?: run {
                            setSubscriptionParameters(
                                0,
                                "",
                                0,
                                ""
                            )
                        }
                        getSubscriptionTimeLeft()
                    }
                )
        }

    suspend fun getLastActiveSubscriptionOfUser(): Result<Long> =
        requireLogin(::userNotLoggedIn) {
            subscriptionApiService.getActiveSubscriptionPlan()
                .mapEntityOrNull(
                    getOne = { it.singleResult },
                    mapOne = { it?.remained ?: 0 }
                )
        }

    suspend fun getActiveSubscriptionOfUserInfo(): Result<PurchasedSubscription> =
        requireLogin(::userNotLoggedIn) {
            subscriptionApiService.getActiveSubscriptionPlan()
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = {
                        setSubscriptionParameters(
                            it.remained,
                            it.status,
                            it.usedSubscriptionPercentage,
                            it.plan.name
                        )
                        it.toDomain()
                    },
                    nullError = Error.Unknown
                )
        }

    suspend fun checkVoucher(voucherHash: String): Result<Voucher> =
        requireLogin(::userNotLoggedIn) {
            subscriptionApiService.checkVoucher(voucherHash)
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = { it.toDomain() },
                    nullError = Error.NotFound
                ).also {
                    if (it is Result.Success)
                        preferences.voucherHash = it.data.hash
                }
        }

    suspend fun requestPlans(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean
    ): Result<SubscriptionRequest> =
        requireLogin(::userNotLoggedIn) {
            val voucher = arrayOf(voucherHash)
            subscriptionApiService.requestSubscriptionPlans(
                planId,
                redirectUri,
                sendLinkToParent,
                voucher
            ).mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.Unknown
            )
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
        val vouchers = preferences.voucherHash ?: ""
        val voucher: Array<String?> = arrayOf(vouchers)
        return subscriptionApiService.validateBazarPaymentAndActivatePodSubscription(
            id,
            cafeBazarProductId,
            purchaseToken,
            voucher
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it }
        ).also {
            if (it is Result.Success) {
                resetVoucherPref()
                preferences.userEndSubscriptionDialogShowed = false
                setSubscriptionTimeLeft(remainedTime)
            }
        }
    }

    suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ): Result<Boolean> =
        subscriptionApiService.validateMyketPaymentAndActivatePodSubscription(
            id,
            myketProductId,
            purchaseToken
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it }
        ).also {
            if (it is Result.Success) {
                resetVoucherPref()
                setSubscriptionTimeLeft(remainedTime)
            }
        }

    suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String? {
        val vouchers = arrayOf(voucher)
        return subscriptionApiService.getBazaarJWT(subscriptionPlanId, bazarProductId, vouchers)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            ).getOrNull()
    }

    fun getVoucher(): String? {
        return preferences.voucherHash
    }

    fun resetVoucherPref() {
        preferences.voucherHash = ""
    }

    suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus> =
        requireLogin(::userNotLoggedIn) {
            subscriptionApiService.checkUserUsageSubscriptionStatus()
                .mapEntityOrError(
                    getOne = { it.singleResult },
                    mapOne = {
                        val isEndDialogShowedBefore = preferences.userEndSubscriptionDialogShowed
                        it.toDomain(isEndDialogShowedBefore)
                    },
                    nullError = Error.Unknown
                ).also {
                    if (it is Result.Success) {
                        val isEndDialogShowedBefore = preferences.userEndSubscriptionDialogShowed
                        if (it.data.isCandidForPurchase && !isEndDialogShowedBefore)
                            preferences.userEndSubscriptionDialogShowed = true
                    }
                }
        }


    /**
     * zypod collaboration
     */

    private fun checkNeedFamilyZypodCollaboration() {
        val lastSavedTime = preferences.lastFamilyCheckTimeForZypodCollaboration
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
        if (days > 0) preferences.needFamilyCheckedForZypodCollaboration = true
    }

    suspend fun checkAndActiveZypodCollaborationSubscription(): Result<Boolean> {
        checkNeedFamilyZypodCollaboration()
        val needFamilyCheck = preferences.needFamilyCheckedForZypodCollaboration
        return subscriptionApiService.checkAndActiveZypodCollaborationSubscription(needFamilyCheck)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            ).also {
                if (it is Result.Success && needFamilyCheck) {
                    preferences.needFamilyCheckedForZypodCollaboration = false
                    preferences.lastFamilyCheckTimeForZypodCollaboration =
                        System.currentTimeMillis()
                }
            }
    }


    suspend fun getCachedSubscriptionStatus(): Result<PurchasedSubscription> =
        requireLogin(::userNotLoggedIn) {
            val isConfirm = preferences.subscriptionIsConfirm()
            val name = preferences.subscriptionName
            val remainedTimeMillis = preferences.subscriptionTimeEnds - System.currentTimeMillis()

            if (!isConfirm || name.isEmpty() || remainedTimeMillis < 1)
                return@requireLogin Result.Error(Error.EmptyResult)

            Result.Success(PurchasedSubscription(isConfirm, remainedTimeMillis, name))
        }

}
