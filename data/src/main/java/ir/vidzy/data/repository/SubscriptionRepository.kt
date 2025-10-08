package ir.vidzy.data.repository

import ir.kidzy.logger.Logger
import ir.vidzy.data.source.SubscriptionDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.Voucher
import ir.vidzy.domain.repository.ISubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SubscriptionRepository @Inject constructor(private val subscriptionDataSource: SubscriptionDataSource) :
    ISubscriptionRepository {

    override fun saveSubscriptionTimeEnds(milliSeconds: Long) {
        subscriptionDataSource.setSubscriptionTimeLeft(milliSeconds)
    }

    override fun getSubscriptionTimeEnds(): Long = subscriptionDataSource.getSubscriptionTimeLeft()

    override fun getSubscriptionPlanPercentage(): Int =
        subscriptionDataSource.getSubscriptionPlanPercentage()

    override fun subscriptionStatusIsConfirm(): Boolean = subscriptionDataSource.subscriptionStatusIsConfirm()

    override suspend fun updateSubscriptionStatus(): Result<Long> =
        subscriptionDataSource.getActiveSubscriptionPlan()


    override suspend fun getAllSubscriptionPlans(
        page: Int,
        pageSize: Int
    ): Result<List<Subscription>> {
        return subscriptionDataSource.getAllPlans(page, pageSize)
    }

    override suspend fun checkVoucher(voucherHash: String): Result<Voucher> =
        subscriptionDataSource.checkVoucher(voucherHash)

    override suspend fun activeFreeSubscriptionPlan(): Result<Boolean> =
        subscriptionDataSource.activeFreeSubscriptionPlan()


    override suspend fun activeSubscriptionPlan(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean
    ): Result<SubscriptionRequest> {
        return subscriptionDataSource.requestPlans(
            planId,
            voucherHash,
            redirectUri,
            sendLinkToParent
        )
    }

    override suspend fun validateBazarPaymentAndActivatePodSubscription(
        id: Long,
        cafeBazarProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ): Result<Boolean> {
        return subscriptionDataSource.validateBazarPaymentAndActivatePodSubscription(
            id,
            cafeBazarProductId,
            purchaseToken,
            remainedTime
        )
    }

    override suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ): Result<Boolean> {
        return subscriptionDataSource.validateMyketPaymentAndActivatePodSubscription(
            id,
            myketProductId,
            purchaseToken,
            remainedTime
        )
    }

    override suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String? {
        return subscriptionDataSource.getBazaarJWT(subscriptionPlanId, bazarProductId, voucher)
    }

    override fun getVoucher(): String? {
        return subscriptionDataSource.getVoucher()
    }

    override fun resetVoucherPref() {
        subscriptionDataSource.resetVoucherPref()
    }

    override suspend fun getLastActiveSubscriptionOfUser(): Result<Long> {
        return subscriptionDataSource.getLastActiveSubscriptionOfUser()
    }

    override suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus> {
        return subscriptionDataSource.checkUserUsageSubscriptionStatus()
    }

    override fun isUserLogIn(): Boolean {
        return subscriptionDataSource.isUserLogIn()
    }

    override suspend fun getActiveSubscriptionOfUserInfo(): Result<PurchasedSubscription> {
        return subscriptionDataSource.getActiveSubscriptionOfUserInfo()
    }

    override suspend fun getUserSubscriptionHistory(): Result<List<PurchaseHistory>> {
        return subscriptionDataSource.getUserSubscriptionHistory()
    }

    override suspend fun checkAndActiveZypodCollaborationSubscription(): Result<Boolean> {
        return subscriptionDataSource.checkAndActiveZypodCollaborationSubscription()
    }

    override fun isZypodCollaborationSubscription(): Boolean {
        return subscriptionDataSource.isZypodCollaborationSubscription()
    }


    override fun getActiveSubscriptionOfUser(needUpdate: Boolean): Flow<Result<PurchasedSubscription>> =
        flow {
            val cachedSubscription = subscriptionDataSource.getCachedSubscriptionStatus()
            emit(cachedSubscription)
            if (needUpdate) {
                val updatedSubscription = subscriptionDataSource.getActiveSubscriptionOfUserInfo()
                emit(updatedSubscription)
            }
        }


}