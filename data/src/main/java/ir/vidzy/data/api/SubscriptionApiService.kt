package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.ActiveSubscriptionItemDto
import ir.vidzy.data.model.response.PurchaseHistoryResponseDto
import ir.vidzy.data.model.response.SubscriptionItemDto
import ir.vidzy.data.model.response.SubscriptionRequestItemDto
import ir.vidzy.data.model.response.UsageSubscriptionStatusItemDto
import ir.vidzy.data.model.response.VoucherItemDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SubscriptionApiService {

    @NeedAuthentication
    @GET("api/subscriptionplan/getAllCashSubscriptionPlans")
    suspend fun getAllSubscriptionPlans(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
        @Query("enable") enable: Boolean = true,
    ): GenericResponse<SubscriptionItemDto>


    @NeedAuthentication
    @GET("api/usersubscription/getLastActiveSubscriptionOfUser")
    suspend fun getActiveSubscriptionPlan(): GenericResponse<ActiveSubscriptionItemDto>

    @NeedAuthentication
    @GET("api/usersubscription/validate-voucher")
    suspend fun checkVoucher(
        @Query("hash") voucherHash: String,
    ): GenericResponse<VoucherItemDto>


    @NeedAuthentication
    @GET("api/usersubscription/requestSubscriptionPlanByUser")
    suspend fun requestSubscriptionPlans(
        @Query("subscriptionPlanId") planId: Long,
        @Query("frontEndRedirectURI") redirectUri: String,
        @Query("sendPaymentLinkToParentMobile") sendLikeToParent: Boolean,
        @Query("vouchers") vouchers: Array<String?>,
    ): GenericResponse<SubscriptionRequestItemDto>

    @NeedAuthentication
    @GET("api/usersubscription/validateBazarPaymentAndActivatePodSubscription/V2")
    suspend fun validateBazarPaymentAndActivatePodSubscription(
        @Query("subscriptionPlanId") subscriptionPlanId: Long,
        @Query("bazarProductId") bazarProductId: String,
        @Query("purchaseToken") purchaseToken: String,
        @Query("vouchers") vouchers: Array<String?>
    ): GenericResponse<Boolean>

    @NeedAuthentication
    @GET("api/usersubscription/validateMyketPaymentAndActivatePodSubscription/V2")
    suspend fun validateMyketPaymentAndActivatePodSubscription(
        @Query("subscriptionPlanId") subscriptionPlanId: Long,
        @Query("myketProductId") myketProductId: String,
        @Query("purchaseToken") purchaseToken: String
    ): GenericResponse<Boolean>


    @NeedAuthentication
    @GET("api/usersubscription/getBazarJWT")
    suspend fun getBazaarJWT(
        @Query("subscriptionPlanId") subscriptionPlanId: Long,
        @Query("bazarProductId") bazarProductId: String,
        @Query("vouchers") vouchers: Array<String>
    ): GenericResponse<String>


    @NeedAuthentication
    @GET("api/usersubscription/check-days-number-passed-related-to-subscription-status")
    suspend fun checkUserUsageSubscriptionStatus(): GenericResponse<UsageSubscriptionStatusItemDto>

    @NeedAuthentication
    @GET("api/usersubscription/Inquiry-user-or-sibble-zypod-authorization-and-activation-subscription")
    suspend fun checkAndActiveZypodCollaborationSubscription(
        @Query("isFamilyCheck") needFamilyCheck: Boolean
    ):GenericResponse<Boolean>



    @NeedAuthentication
    @GET("api/usersubscription/subscription-history")
    suspend fun getUserSubscriptionHistory(): GenericResponse<PurchaseHistoryResponseDto>

}