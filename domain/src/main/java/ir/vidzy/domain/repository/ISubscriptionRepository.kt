package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ISubscriptionRepository {

    fun saveSubscriptionTimeEnds(milliSeconds: Long)

    fun getSubscriptionTimeEnds(): Long
    fun getSubscriptionPlanPercentage(): Int

    fun subscriptionStatusIsConfirm(): Boolean

    suspend fun updateSubscriptionStatus(): Result<Long>

    suspend fun getAllSubscriptionPlans(page: Int, pageSize: Int): Result<List<Subscription>>

    suspend fun checkVoucher(voucherHash: String ): Result<Voucher>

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

    suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus>

    fun isUserLogIn(): Boolean

    suspend fun getActiveSubscriptionOfUserInfo(): Result<PurchasedSubscription>

    suspend fun getUserSubscriptionHistory(): Result<List<PurchaseHistory>>

    suspend fun checkAndActiveZypodCollaborationSubscription() : Result<Boolean>

    fun isZypodCollaborationSubscription() : Boolean

    fun getActiveSubscriptionOfUser(needUpdate: Boolean): Flow<Result<PurchasedSubscription>>


}