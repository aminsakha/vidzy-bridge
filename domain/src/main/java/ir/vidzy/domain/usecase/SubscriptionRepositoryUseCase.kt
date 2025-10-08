package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class SubscriptionRepositoryUseCase @Inject constructor(private val iSubscriptionRepository: ISubscriptionRepository) {

    fun saveSubscriptionTimeEnds(milliSeconds: Long) =
        iSubscriptionRepository.saveSubscriptionTimeEnds(milliSeconds)

    fun getSubscriptionTimeEnds(): Long = iSubscriptionRepository.getSubscriptionTimeEnds()

    fun getSubscriptionPlanPercentage(): Int =
        iSubscriptionRepository.getSubscriptionPlanPercentage()

    fun subscriptionStatusIsConfirm(): Boolean = iSubscriptionRepository.subscriptionStatusIsConfirm()

    suspend fun updateSubscriptionStatus(): Result<Long> =
        iSubscriptionRepository.updateSubscriptionStatus()

    suspend fun getAllSubscriptionPlans(page: Int = 0, pageSize: Int = 100) =
        iSubscriptionRepository.getAllSubscriptionPlans(page, pageSize)

    suspend fun checkVoucher(voucherHash: String) =
        iSubscriptionRepository.checkVoucher(voucherHash)

    suspend fun activeSubscriptionPlan(
        selectedPlan: Subscription,
        voucher: String,
        redirectUri: String,
        sendLinkToParent: Boolean
    ) = iSubscriptionRepository.activeSubscriptionPlan(
        selectedPlan.id,
        voucher,
        redirectUri,
        sendLinkToParent
    )

    suspend fun activeFreeSubscriptionPlan() = iSubscriptionRepository.activeFreeSubscriptionPlan()

    suspend fun validateBazarPaymentAndActivatePodSubscription(
        id: Long,
        cafeBazarProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ) = iSubscriptionRepository.validateBazarPaymentAndActivatePodSubscription(
        id,
        cafeBazarProductId,
        purchaseToken,
        remainedTime
    )


    suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ) = iSubscriptionRepository.validateMyketPaymentAndActivatePodSubscription(
        id,
        myketProductId,
        purchaseToken,
        remainedTime
    )

    suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String? = iSubscriptionRepository.getBazaarJWT(subscriptionPlanId, bazarProductId, voucher)

    fun getVoucher(): String? = iSubscriptionRepository.getVoucher()

    fun resetVoucherPref() = iSubscriptionRepository.resetVoucherPref()

    suspend fun getLastActiveSubscriptionOfUser(): Result<Long> =
        iSubscriptionRepository.getLastActiveSubscriptionOfUser()

    suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus> =
        iSubscriptionRepository.checkUserUsageSubscriptionStatus()

    fun isUserLogIn(): Boolean = iSubscriptionRepository.isUserLogIn()


    suspend fun getActiveSubscriptionOfUserInfo() =
        iSubscriptionRepository.getActiveSubscriptionOfUserInfo()

    suspend fun getUserSubscriptionHistory(): Result<List<PurchaseHistory>> =
        iSubscriptionRepository.getUserSubscriptionHistory()

    suspend fun checkAndActiveZypodCollaborationSubscription() =
        iSubscriptionRepository.checkAndActiveZypodCollaborationSubscription()
//        Result.Success(true)

    fun isZypodCollaborationSubscription() =
        iSubscriptionRepository.isZypodCollaborationSubscription()

    fun getActiveSubscriptionOfUser(needUpdate: Boolean) =
        iSubscriptionRepository.getActiveSubscriptionOfUser(needUpdate)

}