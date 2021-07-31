package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.launch

class SubscriptionViewModel @ViewModelInject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase
) : BaseViewModel() {

    val subscriptionPlans: MutableLiveData<List<SubscriptionModel>> = MutableLiveData()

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


}