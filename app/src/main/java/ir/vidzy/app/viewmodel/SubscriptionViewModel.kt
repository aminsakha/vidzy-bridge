package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.BuildConfig.PAYMENT_REDIRECT_URL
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

    private var selectedPlanId = 0L

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()
    val paymentUrl: MutableLiveData<String?> = MutableLiveData()

    init {
        loadSubscriptionsPlans()
    }


    private fun loadSubscriptionsPlans() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()

            when(val response = subscriptionRepositoryUseCase.getAllSubscriptionPlans().also { stopLoading() }) {
                is Result.Success -> {
                    subscriptionPlans.value = response.data.map { it.toPresentation() }
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

    fun setSelectedPlanId(planId: Long) {
        selectedPlanId = planId
    }

    fun requestForPaymentUrl(redirectUri: String) {
        if (selectedPlanId == 0L) {
            errorEvent.value = ErrorEvent(textRes = R.string.subscription_plan_not_selected_error)
            return
        }

        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()

            when(val response = subscriptionRepositoryUseCase.activeSubscriptionPlan(selectedPlanId, redirectUri).also { stopLoading() }) {
                is Result.Success -> {
                    paymentUrl.value = response.data.paymentURL
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

}