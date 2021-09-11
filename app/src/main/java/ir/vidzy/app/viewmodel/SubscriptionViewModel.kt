package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.launch

class SubscriptionViewModel @ViewModelInject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
) : BaseViewModel() {

    private var selectedPlan: SubscriptionModel? = null

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val paymentUrl: MutableLiveData<String?> = MutableLiveData()

    enum class SubscriptionState { SELECT_PLAN, SET_VOUCHER }

    var currentState: MutableLiveData<SubscriptionState> = MutableLiveData()
    private var lastState: SubscriptionState? = null

    init {
        showSelectPlanState()
        loadSubscriptionsPlans()
    }

    /**
     * State
     */

    fun isSelectPlanState(): Boolean = currentState.value == SubscriptionState.SELECT_PLAN

    private fun showSelectPlanState() {
        changeState(SubscriptionState.SELECT_PLAN)
    }

    fun isSetVoucherState(): Boolean = currentState.value == SubscriptionState.SET_VOUCHER

    fun showSetVoucherState() {
        selectedPlan?.let {
            changeState(SubscriptionState.SET_VOUCHER)
        } ?: kotlin.run {
            errorEvent.value = ErrorEvent(textRes = R.string.subscription_plan_not_selected_error)
        }

    }

    private fun changeState(newState: SubscriptionState) {
        lastState = currentState.value
        currentState.value = newState
    }

    fun backToTheLastState() {
        lastState?.let {
            currentState.value = it
        }
    }

    /**
     * Selected plan
     */

    fun selectedPlanName(): String? = selectedPlan?.name


    private fun loadSubscriptionsPlans() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()

            when (val response =
                subscriptionRepositoryUseCase.getAllSubscriptionPlans().also { stopLoading() }) {
                is Result.Success -> {
                    subscriptionPlans.value = response.data.map { it.toPresentation() }
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

    fun setSelectedPlan(plan: SubscriptionModel) {
        selectedPlan = plan
    }

    private fun createRedirectUrl(secondsLeft: Long): String {
        return BuildConfig.PAYMENT_REDIRECT_URL + "?timeLeft=$secondsLeft"
    }

    fun requestForPaymentUrl() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()

            when (val response = subscriptionRepositoryUseCase.activeSubscriptionPlan(
                selectedPlan!!.id,
                createRedirectUrl(selectedPlan!!.seconds)
            ).also { stopLoading() }) {
                is Result.Success -> {
                    paymentUrl.value = response.data.paymentURL
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

}