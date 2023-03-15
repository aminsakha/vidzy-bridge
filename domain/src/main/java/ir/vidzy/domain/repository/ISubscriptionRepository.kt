package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PeriodType
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.Voucher

interface ISubscriptionRepository {

    fun saveSubscriptionTimeEnds(milliSeconds: Long)

    fun getSubscriptionTimeEnds(): Long

    fun hasSubscription(): Boolean

    suspend fun updateSubscriptionStatus(): Result<Long>

    suspend fun getAllSubscriptionPlans(page: Int, pageSize: Int): Result<List<Subscription>>

    suspend fun checkVoucher(voucherHash: String): Result<Voucher>

    suspend fun activeFreeSubscriptionPlan(): Result<Boolean>

    suspend fun activeSubscriptionPlan(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean
    ): Result<SubscriptionRequest>

    suspend fun validateBazarPaymentAndActivatePodSubscription(
        id: Long,
        cafeBazarProductId: String,
        purchaseToken: String,
        remainedTime:Long
    ): Result<Boolean>

    suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime:Long
    ): Result<Boolean>

    suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String?

    fun getVoucher(): String?

    fun resetVoucherPref()

    suspend fun getLastActiveSubscriptionOfUser(): Result<Long>

    suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String
    ): Result<Boolean>

}