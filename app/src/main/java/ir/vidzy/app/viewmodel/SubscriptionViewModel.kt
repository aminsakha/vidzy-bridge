package ir.vidzy.app.viewmodel

import android.content.Context
import androidx.activity.result.ActivityResultRegistry
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.common.IBuySubscription
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.app.model.SubscriptionUiModel
import ir.vidzy.app.model.toDomain
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.usecase.profile.IsUserLogInUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.domain.usecase.subscription.GetAllSubscriptionPlansUseCase
import ir.vidzy.domain.usecase.subscription.GetLastUserActiveSubscriptionUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.SubscriptionStatusIsConfirmUseCase
import ir.vidzy.domain.usecase.subscription.ValidateBazaarPaymentUseCase
import ir.vidzy.domain.usecase.subscription.ValidateMyketPaymentUseCase
import ir.vidzy.domain.usecase.video.GetAllowedWatchTimeFilmUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val isUserLogInUseCase: IsUserLogInUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val subscriptionStatusIsConfirmUseCase: SubscriptionStatusIsConfirmUseCase,
    private val getAllSubscriptionPlansUseCase: GetAllSubscriptionPlansUseCase,
    private val validateBazaarPaymentUseCase: ValidateBazaarPaymentUseCase,
    private val validateMyketPaymentUseCase: ValidateMyketPaymentUseCase,
    private val getLastUserActiveSubscriptionUseCase: GetLastUserActiveSubscriptionUseCase,
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val buySubscription: IBuySubscription,
    private val getAllowedWatchTimeFilmUseCase: GetAllowedWatchTimeFilmUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    private val _subscriptionPlans = MutableStateFlow<List<SubscriptionUiModel>>(emptyList())
    val subscriptionPlans = _subscriptionPlans.asStateFlow()

    private val _remainTimer = MutableStateFlow<FormattedTimeUiModel?>(null)
    val remainTimer = _remainTimer.asStateFlow()

    val marketStatus = buySubscription.purchaseStatus

    private var selectedPlan: SubscriptionUiModel? = null

    init {
        loadSubscriptionsPlans()
        getLastActiveSubscriptionTime()
    }

    fun loadSubscriptionsPlans() = viewModelScope.launch {
        startLoading()
        when (val response = getAllSubscriptionPlansUseCase()) {
            is Result.Success -> {
                _subscriptionPlans.value = response.data.map { it.toPresentation() }
            }

            is Result.Error -> handleError(response.error)
        }
        stopLoading()
    }

    fun startPurchase(
        context: Context,
        registry: ActivityResultRegistry,
        plan: SubscriptionUiModel,
        voucher: String = ""
    ) {
        selectedPlan = plan
        sendPurchaseEvent(plan)
        viewModelScope.launch {
            buySubscription.launchPurchaseFlow(context, registry, plan.toDomain(), voucher)
        }
    }

    fun verifyMarketPurchase(context: Context, token: String, plan: SubscriptionUiModel) {
        viewModelScope.launch {
            startLoading()
            val result = when (BuildConfig.FLAVOR) {
                "bazaar" -> validateBazaarPaymentUseCase(
                    plan.id,
                    plan.cafeBazarProductId.orEmpty(),
                    token,
                    plan.calculateDuration(),
                    plan.voucher.orEmpty()
                )

                "myket" -> validateMyketPaymentUseCase(
                    plan.id, plan.myketProductId.orEmpty(), token, plan.calculateDuration()
                )

                else -> Result.Error(ir.vidzy.domain.base.Error.Unknown)
            }

            if (result is Result.Success && result.data) {
                buySubscription.consumeProduct(context, token)
            } else {
            }
            stopLoading()
        }
    }

    private fun getLastActiveSubscriptionTime() = viewModelScope.launch {
        when (val result = getActiveSubscriptionOfUserInfoUseCase()) {
            is Result.Success -> {
                val seconds = result.data.remained / 1000
                _remainTimer.value = seconds.toFormattedTime()
            }

            else -> Unit
        }
    }

    private fun Long.toFormattedTime(): FormattedTimeUiModel {
        val days = TimeUnit.SECONDS.toDays(this)
        val hours = TimeUnit.SECONDS.toHours(this) % 24
        val minutes = TimeUnit.SECONDS.toMinutes(this) % 60
        val seconds = this % 60
        return FormattedTimeUiModel(days.toInt(), hours, minutes, seconds)
    }

    private fun SubscriptionUiModel.calculateDuration(): Long {
        val weight = when (periodType) {
            SubscriptionDuration.DAILY -> 24 * 60 * 60 * 1000L
            SubscriptionDuration.MONTHLY -> 30 * 24 * 60 * 60 * 1000L
            SubscriptionDuration.YEARLY -> 365 * 24 * 60 * 60 * 1000L
        }
        return periodCount * weight
    }

    private fun sendPurchaseEvent(plan: SubscriptionUiModel) {
        sendEventUseCase(
            AppAnalyticsEvents.SubscriptionPurchaseSelect(
                planName = plan.name,
                marketType = BuildConfig.FLAVOR
            )
        )
    }

    override fun onCleared() {
        buySubscription.dispose()
        super.onCleared()
    }
}
