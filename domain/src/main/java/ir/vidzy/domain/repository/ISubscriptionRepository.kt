package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.Voucher
import kotlinx.coroutines.flow.Flow

interface ISubscriptionRepository {

    fun isZypodSubscriptionDialogSkipped(): Boolean

    fun setZypodSubscriptionDialogSkipped(isSkipped: Boolean)

    fun saveSubscriptionTimeEnds(milliSeconds: Long)

    fun getSubscriptionTimeEnds(): Long

    fun getSubscriptionPlanPercentage(): Int

    fun subscriptionStatusIsConfirm(): Boolean

    suspend fun updateSubscriptionStatus(): Result<Long>

    suspend fun getAllSubscriptionPlans(page: Int, pageSize: Int): Result<List<Subscription>>

    suspend fun checkVoucher(voucherHash: String): Result<Voucher>

    suspend fun activeFreeSubscriptionPlan(): Result<Boolean>

    // this is used in direct variant
    suspend fun activeSubscriptionPlan(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean,
    ): Result<SubscriptionRequest>

    suspend fun validateBazarPaymentAndActivatePodSubscription(
        id: Long,
        cafeBazarProductId: String,
        purchaseToken: String,
        remainedTime: Long,
    ): Result<Boolean>

    suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long,
    ): Result<Boolean>

    suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String,
    ): String?

    fun getVoucher(): String?

    fun resetVoucherPref()

    suspend fun getLastActiveSubscriptionOfUser(): Result<Long>

    suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus>

    suspend fun getActiveSubscriptionOfUserInfo(): Result<PurchasedSubscription>

    fun isZypodCollaborationSubscription(): Boolean

    fun getActiveSubscriptionOfUser(needUpdate: Boolean): Flow<Result<PurchasedSubscription>>
}
