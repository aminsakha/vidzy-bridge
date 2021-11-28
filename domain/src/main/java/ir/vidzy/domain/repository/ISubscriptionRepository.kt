package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PeriodType
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.Voucher

interface ISubscriptionRepository {

    fun saveSubscriptionTimeEnds(milliSeconds: Long)

    fun getSubscriptionTimeEnds(): Long

    suspend fun getSubscriptionStatus(): Result<Long>

    suspend fun getAllSubscriptionPlans(page: Int, pageSize: Int) : Result<List<Subscription>>

    suspend fun checkVoucher(voucherHash: String): Result<Voucher>

    suspend fun activeSubscriptionPlan(planId: Long, voucherHash:String?, redirectUri: String) : Result<SubscriptionRequest>

    suspend fun getCreditWithSign () : Result<Long>

    suspend fun payInvoiceByCreditWithSign (invoiceId : Long) : Result<Boolean>

}