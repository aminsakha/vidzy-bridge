package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.SubscriptionApiService
import ir.vidzy.data.datasource.BaseDataSource
import ir.vidzy.data.extension.getOrNull
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapEntityOrNull
import ir.vidzy.data.model.response.ActiveSubscriptionItemDto
import ir.vidzy.data.model.response.UsageSubscriptionStatusItemDto
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.Voucher
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRemoteDataSource @Inject constructor(
    private val subscriptionApiService: SubscriptionApiService
) : BaseDataSource() {

    suspend fun getAllPlans(page: Int, pageSize: Int): Result<List<Subscription>> =
        subscriptionApiService.getAllSubscriptionPlans(page, pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() }
            )

    suspend fun getActiveSubscriptionPlan(): Result<ActiveSubscriptionItemDto> =
        subscriptionApiService.getActiveSubscriptionPlan()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )

    suspend fun getLastActiveSubscriptionOfUser(): Result<Long> =
        subscriptionApiService.getActiveSubscriptionPlan()
            .mapEntityOrNull(
                getOne = { it.singleResult },
                mapOne = { it?.remained ?: 0 }
            )

    suspend fun getActiveSubscriptionOfUserInfo(): Result<ActiveSubscriptionItemDto> =
        subscriptionApiService.getActiveSubscriptionPlan()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.Unknown
            )

    suspend fun checkVoucher(voucherHash: String): Result<Voucher> =
        subscriptionApiService.checkVoucher(voucherHash)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.NotFound
            )

    suspend fun requestPlans(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean
    ): Result<SubscriptionRequest> {
        val voucher = arrayOf(voucherHash)
        return subscriptionApiService.requestSubscriptionPlans(
            planId,
            redirectUri,
            sendLinkToParent,
            voucher
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it.toDomain() },
            nullError = Error.Unknown
        )
    }

    suspend fun validateBazarPaymentAndActivatePodSubscription(
        id: Long,
        cafeBazarProductId: String,
        purchaseToken: String,
        vouchers: String
    ): Result<Boolean> {
        val voucher: Array<String?> = arrayOf(vouchers)
        return subscriptionApiService.validateBazarPaymentAndActivatePodSubscription(
            id,
            cafeBazarProductId,
            purchaseToken,
            voucher
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it }
        )
    }

    suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String
    ): Result<Boolean> =
        subscriptionApiService.validateMyketPaymentAndActivatePodSubscription(
            id,
            myketProductId,
            purchaseToken
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it }
        )

    suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String? {
        val vouchers = arrayOf(voucher)
        return subscriptionApiService.getBazaarJWT(subscriptionPlanId, bazarProductId, vouchers)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            ).getOrNull()
    }

    suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatusItemDto> =
        subscriptionApiService.checkUserUsageSubscriptionStatus()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.Unknown
            )

    /**
     * zypod collaboration
     */

    suspend fun checkAndActiveZypodCollaborationSubscription(needFamilyCheck: Boolean): Result<Boolean> =
        subscriptionApiService.checkAndActiveZypodCollaborationSubscription(needFamilyCheck)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )

}