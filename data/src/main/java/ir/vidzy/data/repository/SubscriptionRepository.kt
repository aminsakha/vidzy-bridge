package ir.vidzy.data.repository

import ir.vidzy.data.datasource.remote.SubscriptionRemoteDataSource
import ir.vidzy.data.extension.mapResultOrError
import ir.vidzy.data.extension.mapResultOrHandleError
import ir.vidzy.data.extension.mapResultsTrueOrFalse
import ir.vidzy.data.extension.requireLogin
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.Voucher
import ir.vidzy.domain.repository.ISubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class SubscriptionRepository @Inject constructor(
    private val subscriptionRemoteDataSource: SubscriptionRemoteDataSource,
    private val preferences: VidzyPreferences
) : ISubscriptionRepository {

    fun userNotLoggedIn() = !preferences.isUserLoggedIn()

    override suspend fun getAllSubscriptionPlans(
        page: Int,
        pageSize: Int
    ): Result<List<Subscription>> = subscriptionRemoteDataSource.getAllPlans(page, pageSize)

    override suspend fun updateSubscriptionStatus(): Result<Long> =
        requireLogin(::userNotLoggedIn) {
            subscriptionRemoteDataSource.getActiveSubscriptionPlan()
                .mapResultOrHandleError(
                    call = { data ->
                        setSubscriptionParameters(
                            data.remained,
                            data.status,
                            data.usedSubscriptionPercentage,
                            data.plan.name
                        )
                        getSubscriptionTimeEnds()
                    },
                    error = { error ->
                        if (error == Error.NotFound) {
                            setSubscriptionParameters(
                                0,
                                "",
                                0,
                                ""
                            )
                            error
                        } else {
                            error
                        }
                    }
                )
        }

    override fun saveSubscriptionTimeEnds(milliSeconds: Long) {
        setSubscriptionTimeLeft(milliSeconds)
    }

    override fun getSubscriptionTimeEnds(): Long = preferences.subscriptionTimeEnds

    override fun getSubscriptionPlanPercentage(): Int =
        preferences.usedSubscriptionPercentage

    override fun subscriptionStatusIsConfirm(): Boolean {
        if (!preferences.isUserLoggedIn())
            return false
        return preferences.subscriptionIsConfirm()
    }

    override suspend fun checkVoucher(voucherHash: String): Result<Voucher> =
        requireLogin(::userNotLoggedIn) {
            subscriptionRemoteDataSource.checkVoucher(voucherHash)
                .also {
                    if (it is Result.Success)
                        preferences.voucherHash = it.data.hash
                }
        }

    override suspend fun activeFreeSubscriptionPlan(): Result<Boolean> =
        subscriptionRemoteDataSource.getAllPlans(0, 100)
            .mapResultsTrueOrFalse {
                val subscriptionList: List<Subscription> = it
                var isActiveFreeSubscription = false
                for (subscription in subscriptionList) {
                    if (subscription.price == 0) {
                        if (requestFreePlans(subscription)) {
                            subscriptionRemoteDataSource.getActiveSubscriptionPlan()
                            isActiveFreeSubscription = true
                        } else {
                            isActiveFreeSubscription = false
                        }
                    }
                }
                isActiveFreeSubscription
            }

    private suspend fun requestFreePlans(subscription: Subscription): Boolean =
        when (activeSubscriptionPlan(subscription.id, "", "", false)) {
            is Result.Success -> true
            else -> false
        }

    override suspend fun activeSubscriptionPlan(
        planId: Long,
        voucherHash: String?,
        redirectUri: String,
        sendLinkToParent: Boolean
    ): Result<SubscriptionRequest> =
        requireLogin(::userNotLoggedIn) {
            subscriptionRemoteDataSource.requestPlans(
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
    ): Result<Boolean> =
        subscriptionRemoteDataSource.validateBazarPaymentAndActivatePodSubscription(
            id,
            cafeBazarProductId,
            purchaseToken,
            preferences.voucherHash ?: ""
        ).mapResultOrError { data ->
            resetVoucherPref()
            preferences.userEndSubscriptionDialogShowed = false
            setSubscriptionTimeLeft(remainedTime)
            data
        }

    override suspend fun validateMyketPaymentAndActivatePodSubscription(
        id: Long,
        myketProductId: String,
        purchaseToken: String,
        remainedTime: Long
    ): Result<Boolean> =
        subscriptionRemoteDataSource.validateMyketPaymentAndActivatePodSubscription(
            id,
            myketProductId,
            purchaseToken
        ).mapResultOrError { data ->
            resetVoucherPref()
            setSubscriptionTimeLeft(remainedTime)
            data
        }

    override suspend fun getBazaarJWT(
        subscriptionPlanId: Long,
        bazarProductId: String,
        voucher: String
    ): String? =
        subscriptionRemoteDataSource.getBazaarJWT(subscriptionPlanId, bazarProductId, voucher)

    override fun getVoucher(): String? = preferences.voucherHash

    override fun resetVoucherPref() {
        preferences.voucherHash = ""
    }

    override suspend fun getLastActiveSubscriptionOfUser(): Result<Long> =
        requireLogin(::userNotLoggedIn) {
            subscriptionRemoteDataSource.getLastActiveSubscriptionOfUser()
        }

    override suspend fun checkUserUsageSubscriptionStatus(): Result<UsageSubscriptionStatus> =
        requireLogin(::userNotLoggedIn) {
            subscriptionRemoteDataSource.checkUserUsageSubscriptionStatus()
                .mapResultOrError { data ->
                    val isEndDialogShowedBefore = preferences.userEndSubscriptionDialogShowed
                    if (data.isCandidForPurchase && !isEndDialogShowedBefore)
                        preferences.userEndSubscriptionDialogShowed = true
                    data.toDomain(isEndDialogShowedBefore)
                }
        }

    override suspend fun getActiveSubscriptionOfUserInfo(): Result<PurchasedSubscription> =
        requireLogin(::userNotLoggedIn) {
            subscriptionRemoteDataSource.getActiveSubscriptionOfUserInfo()
                .mapResultOrError {
                    setSubscriptionParameters(
                        it.remained,
                        it.status,
                        it.usedSubscriptionPercentage,
                        it.plan.name
                    )
                    it.toDomain()
                }
        }

    override suspend fun checkAndActiveZypodCollaborationSubscription(): Result<Boolean> {
        checkNeedFamilyZypodCollaboration()
        val needFamilyCheck = preferences.needFamilyCheckedForZypodCollaboration
        return subscriptionRemoteDataSource.checkAndActiveZypodCollaborationSubscription(
            needFamilyCheck
        )
            .mapResultOrError { data ->
                preferences.needFamilyCheckedForZypodCollaboration = false
                preferences.lastFamilyCheckTimeForZypodCollaboration = System.currentTimeMillis()
                data
            }
    }

    override fun isZypodCollaborationSubscription(): Boolean {
        val subscriptionName = preferences.subscriptionName
        return subscriptionName.contains("زیپاد")
    }

    override fun getActiveSubscriptionOfUser(needUpdate: Boolean): Flow<Result<PurchasedSubscription>> =
        flow {
            val cachedSubscription =
                requireLogin(::userNotLoggedIn) { getCachedSubscriptionStatus() }
            emit(cachedSubscription)
            if (needUpdate) {
                val updatedSubscription = requireLogin(::userNotLoggedIn) {
                    subscriptionRemoteDataSource.getActiveSubscriptionOfUserInfo()
                        .mapResultOrError { it.toDomain() }
                }
                emit(updatedSubscription)
            }
        }

    private fun setSubscriptionTimeLeft(milliSeconds: Long) {
        preferences.subscriptionTimeEnds = milliSeconds
    }

    private fun setSubscriptionParameters(
        milliSeconds: Long,
        status: String,
        usedSubscriptionPercentage: Int,
        subscriptionPlanName: String
    ) {
        preferences.subscriptionTimeEnds = milliSeconds
        preferences.subscriptionStatus = status
        preferences.usedSubscriptionPercentage = usedSubscriptionPercentage
        preferences.subscriptionName = subscriptionPlanName
    }

    private fun checkNeedFamilyZypodCollaboration() {
        val lastSavedTime = preferences.lastFamilyCheckTimeForZypodCollaboration
        val currentTime = System.currentTimeMillis()
        val days = TimeUnit.DAYS.convert(currentTime - lastSavedTime, TimeUnit.MILLISECONDS)
        if (days > 0) preferences.needFamilyCheckedForZypodCollaboration = true
    }

    private fun getCachedSubscriptionStatus(): Result<PurchasedSubscription> {
        val isConfirm = preferences.subscriptionIsConfirm()
        val name = preferences.subscriptionName
        val remainedTimeMillis = preferences.subscriptionTimeEnds - System.currentTimeMillis()

        if (!isConfirm || name.isEmpty() || remainedTimeMillis < 1)
            return Result.Error(Error.EmptyResult)

        return Result.Success(PurchasedSubscription(isConfirm, remainedTimeMillis, name))
    }

}
