package ir.vidzy.data.repository

import ir.vidzy.data.source.SubscriptionDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.Voucher
import ir.vidzy.domain.repository.ISubscriptionRepository
import javax.inject.Inject

class SubscriptionRepository @Inject constructor(private val subscriptionDataSource: SubscriptionDataSource) : ISubscriptionRepository {

    override fun saveSubscriptionTimeEnds(milliSeconds: Long) {
        subscriptionDataSource.setSubscriptionTimeLeft(milliSeconds)
    }

    override fun getSubscriptionTimeEnds(): Long = subscriptionDataSource.getSubscriptionTimeLeft()

    override suspend fun getSubscriptionStatus(): Result<Long> {
        return subscriptionDataSource.getActiveSubscriptionPlan()
    }

    override suspend fun getAllSubscriptionPlans(
        page: Int,
        pageSize: Int
    ): Result<List<Subscription>> {
        return subscriptionDataSource.getAllPlans(page, pageSize)
    }

    override suspend fun checkVoucher(voucherHash: String): Result<Voucher> = subscriptionDataSource.checkVoucher(voucherHash)

    override suspend fun activeSubscriptionPlan(planId: Long, voucherHash: String?, redirectUri: String): Result<SubscriptionRequest> {
        return subscriptionDataSource.requestPlans(planId, voucherHash, redirectUri)
    }

    override suspend fun getCreditWithSign(): Result<Long> {
        return subscriptionDataSource.getCreditWithSign()
    }

    override suspend fun payInvoiceByCreditWithSign(invoiceId: Long): Result<Boolean> {
        return subscriptionDataSource.payInvoiceByCreditWithSign(invoiceId)
    }
}