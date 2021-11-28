package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class SubscriptionRepositoryUseCase @Inject constructor(private val iSubscriptionRepository: ISubscriptionRepository) {

    fun saveSubscriptionTimeEnds(milliSeconds: Long) = iSubscriptionRepository.saveSubscriptionTimeEnds(milliSeconds)

    fun getSubscriptionTimeEnds(): Long = iSubscriptionRepository.getSubscriptionTimeEnds()

    suspend fun getSubscriptionStatus() = iSubscriptionRepository.getSubscriptionStatus()

    suspend fun getAllSubscriptionPlans(page: Int = 0, pageSize: Int = 100) = iSubscriptionRepository.getAllSubscriptionPlans(page, pageSize)

    suspend fun checkVoucher(voucherHash: String) = iSubscriptionRepository.checkVoucher(voucherHash)

    suspend fun activeSubscriptionPlan(planId: Long, voucher: String, redirectUri: String) = iSubscriptionRepository.activeSubscriptionPlan(planId,voucher, redirectUri)

    suspend fun getCreditWithSign () = iSubscriptionRepository.getCreditWithSign()

    suspend fun payInvoiceByCreditWithSign (invoiceId : Long) = iSubscriptionRepository.payInvoiceByCreditWithSign(invoiceId)
}