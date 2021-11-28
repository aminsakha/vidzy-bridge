package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.ActiveSubscriptionItem
import ir.vidzy.data.model.response.SubscriptionItem
import ir.vidzy.data.model.response.SubscriptionRequestItem
import ir.vidzy.data.model.response.VoucherItem
import ir.vidzy.data.model.response.adapter.GenericResponse
import ir.vidzy.domain.model.Voucher
import retrofit2.http.GET
import retrofit2.http.Query

interface SubscriptionApiService {

    @GET("api/subscriptionplan/getAllCashSubscriptionPlans")
    suspend fun getAllSubscriptionPlans(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
    ) : GenericResponse<SubscriptionItem>


    @NeedAuthentication
    @GET("api/usersubscription/getLastActiveSubscriptionOfUser")
    suspend fun getActiveSubscriptionPlan() : GenericResponse<ActiveSubscriptionItem>

    @GET("api/usersubscription/getVoucherByHash")
    suspend fun checkVoucher(
        @Query("hash") voucherHash: String
    ) : GenericResponse<VoucherItem>

    @NeedAuthentication
    @GET("api/usersubscription/requestSubscriptionPlanByUser")
    suspend fun requestSubscriptionPlans(
        @Query("subscriptionPlanId") planId: Long,
        @Query("frontEndRedirectURI") redirectUri: String,
        @Query("vouchers") voucher: String?,
    ) : GenericResponse<SubscriptionRequestItem>

    @NeedAuthentication
    @GET("api/wallet/getCreditWithSign")
    suspend fun getCreditWithSign(
    ) : GenericResponse<Long>

    @NeedAuthentication
    @GET("api/wallet/payInvoiceByCreditWithSign")
    suspend fun payInvoiceByCreditWithSign(
        @Query("invoiceId") invoiceId: Long,
    ) : GenericResponse<Boolean>
}