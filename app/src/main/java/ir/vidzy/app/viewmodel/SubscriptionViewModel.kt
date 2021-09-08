package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.BuildConfig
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

    private var selectedPlan : SubscriptionModel? = null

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

    fun setSelectedPlan(plan: SubscriptionModel) {
        selectedPlan = plan
    }

    private fun createRedirectUrl(secondsLeft: Long) : String {
        return BuildConfig.PAYMENT_REDIRECT_URL + "?timeLeft=$secondsLeft"
    }

    fun requestForPaymentUrl() {
        selectedPlan?.let {

            if (isLoading())
                return

            viewModelScope.launch {
                startLoading()

                when(val response = subscriptionRepositoryUseCase.activeSubscriptionPlan(it.id, createRedirectUrl(it.seconds)).also { stopLoading() }) {
                    is Result.Success -> {
                        paymentUrl.value = response.data.paymentURL
                    }
                    is Result.Error -> handleError(response.error)
                }
            }

        } ?: kotlin.run {
            errorEvent.value = ErrorEvent(textRes = R.string.subscription_plan_not_selected_error)
        }
    }

}