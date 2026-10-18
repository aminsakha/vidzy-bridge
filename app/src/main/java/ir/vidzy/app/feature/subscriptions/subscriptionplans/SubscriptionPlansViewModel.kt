package ir.vidzy.app.feature.subscriptions.subscriptionplans

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.subscriptions.common.FLAVOR_MYKET
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscription
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscriptionBill
import ir.vidzy.app.feature.subscriptions.subscriptionplans.model.toSubscriptionPlanItemModel
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.usecase.general.GetRemoteConfigUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.domain.usecase.subscription.CheckVoucherUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import ir.vidzy.domain.usecase.subscription.GetAllSubscriptionPlansUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SubscriptionPlansViewModel @Inject constructor(
    private val getAllSubscriptionPlansUseCase: GetAllSubscriptionPlansUseCase,
    private val checkVoucherUseCase: CheckVoucherUseCase,
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val sendEventUseCase: ISendEventUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : MviViewModel<SubscriptionPlansContract.State, SubscriptionPlansContract.Action, SubscriptionPlansContract.Effect>(
    initialUiState = SubscriptionPlansContract.State()
) {

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            if (!checkSubscriptionEnabled()) return@launch
            getSubSubscriptions()
            checkUserStatus()
        }
    }

    private suspend fun checkSubscriptionEnabled(): Boolean {
        val enabled =
            when (
                val result = getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR)
            ) {
                is Result.Success -> result.data.subscriptionEnabled
                is Result.Error -> true
            }
        updateUiState { copy(isSubscriptionEnabled = enabled) }
        if (!enabled) {
            emitSideEffect(SubscriptionPlansContract.Effect.ShowSubscriptionDisabledDialog)
        }
        return enabled
    }

    override fun onAction(action: SubscriptionPlansContract.Action) {
        when (action) {
            is SubscriptionPlansContract.Action.BackClicked -> {
                timerJob?.cancel()
                emitSideEffect(SubscriptionPlansContract.Effect.NavigateBack)
            }

            is SubscriptionPlansContract.Action.OnVoucherChanged ->
                updateUiState { copy(voucher = action.voucher) }

            is SubscriptionPlansContract.Action.SubmitVoucher -> submitVoucher()
            is SubscriptionPlansContract.Action.OnPlanCLicked -> {
                sendEventUseCase(AppAnalyticsEvents.SubscriptionPlanSelect(action.plan.name))
                updateUiState {
                    copy(
                        showBillDialog = true,
                        bill = action.plan.toSubscriptionBill()
                    )
                }
            }

            SubscriptionPlansContract.Action.DismissBillDialog ->
                updateUiState { copy(showBillDialog = false) }

            is SubscriptionPlansContract.Action.ShowPaymentSuccessScreen -> {
                updateUiState { copy(showBillDialog = false) }
                emitSideEffect(SubscriptionPlansContract.Effect.NavigateToSuccess(action.receipt))
            }

            is SubscriptionPlansContract.Action.ShowPaymentErrorScreen ->
                emitSideEffect(
                    SubscriptionPlansContract.Effect.NavigateToError(
                        action.plans,
                        action.bill
                    )
                )

            SubscriptionPlansContract.Action.DismissLoginDialog ->
                updateUiState { copy(showLoginDialog = false) }

            SubscriptionPlansContract.Action.OnLoginClicked -> {
                updateUiState { copy(showLoginDialog = false) }
                emitSideEffect(SubscriptionPlansContract.Effect.ShowLogin)
            }
        }
    }

    private fun getSubSubscriptions() {
        if (uiState.value.isLoading) return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = getAllSubscriptionPlansUseCase()) {
                is Result.Success -> {
                    updateUiState {
                        copy(plansList = result.data.map { it.toSubscriptionPlanItemModel() }
                            .toImmutableList())
                    }
                }
                is Result.Error -> showError(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun checkUserStatus() = viewModelScope.launch {
        val user = getUserProfileUseCase().firstOrNull()
        if (user != null && user.userType == UserType.CHILD && user.isAuthorized) {
            updateUiState { copy(showZipadDialog = true) }
            return@launch
        }

        when (val result = getActiveSubscriptionOfUserInfoUseCase()) {
            is Result.Success -> {
                val expiryTimestamp = System.currentTimeMillis() + result.data.remained
                if (result.data.remained > 0) {
                    updateUiState {
                        copy(
                            activeSubscription = result.data,
                            showActiveSubscriptionDialog = true
                        )
                    }
                    startCountdown(expiryTimestamp)
                }
            }
            else -> Unit
        }
    }

    private fun startCountdown(expiryTimestamp: Long) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = expiryTimestamp - System.currentTimeMillis()
                if (remaining <= 0) {
                    updateUiState { copy(showActiveSubscriptionDialog = false, remainTimer = null) }
                    break
                }
                val seconds = remaining / 1000
                updateUiState { copy(remainTimer = seconds.toFormattedTime()) }
                delay(1000)
            }
        }
    }

    private fun Long.toFormattedTime(): FormattedTimeUiModel {
        val days = TimeUnit.SECONDS.toDays(this)
        val hours = TimeUnit.SECONDS.toHours(this) % 24
        val minutes = TimeUnit.SECONDS.toMinutes(this) % 60
        val seconds = this % 60
        return FormattedTimeUiModel(days.toInt(), hours, minutes, seconds)
    }

    private fun submitVoucher() {
        if (uiState.value.isLoading) return

        if (BuildConfig.FLAVOR == FLAVOR_MYKET) {
            showErrorToast(UiText.StringResource(R.string.subscription_do_not_use_myket_market))
            return
        }

        val voucher = uiState.value.voucher
        if (voucher.isEmpty()) {
            showErrorToast(UiText.StringResource(R.string.subscription_voucher_not_set_error))
            return
        }

        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = checkVoucherUseCase(
                    voucherHash = voucher,
                    subscriptionPlans = uiState.value.plansList.map { it.toSubscription(voucher) }
                )
            ) {
                is Result.Success -> {
                    updateUiState {
                        copy(plansList = result.data.map { it.toSubscriptionPlanItemModel() }
                            .toImmutableList())
                    }
                    showToast(UiText.StringResource(R.string.subscription_voucher_applied))
                }
                is Result.Error -> showError(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun showError(error: Error) {
        if (error == Error.NotLoggedIn) {
            updateUiState { copy(showLoginDialog = true) }
            return
        }
        updateUiState { copy(isLoading = false) }
        showErrorToast(UiText.DynamicString(error.message ?: ""))
    }

    private fun showErrorToast(message: UiText) {
        emitSideEffect(SubscriptionPlansContract.Effect.ShowErrorMessage(message))
    }

    private fun showToast(message: UiText) {
        emitSideEffect(SubscriptionPlansContract.Effect.ShowMessage(message))
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
