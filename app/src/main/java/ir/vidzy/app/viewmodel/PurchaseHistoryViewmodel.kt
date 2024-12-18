package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.PurchaseHistoryModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PurchaseHistoryViewmodel @Inject constructor(
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {


    val userPurchaseHistoryList: MutableLiveData<MutableList<PurchaseHistoryModel>> =
        MutableLiveData()

    init {
        enterPurchaseHistoryPage()
        getUserSubscriptionHistory()
    }


    private fun getUserSubscriptionHistory() {
        startLoading()
        viewModelScope.launch {
            when (val result =
                subscriptionRepositoryUseCase.getUserSubscriptionHistory().also { stopLoading() }) {
                is Result.Success -> {
                    userPurchaseHistoryList.value =
                        result.data.map { item -> item.toPresentation() }.toMutableList()
                }

                is Result.Error -> {
                    userPurchaseHistoryList.value = arrayListOf()
                }
            }
        }
    }

    /**
     * events
     */

    private fun enterPurchaseHistoryPage() {
        eventManager.enterPurchaseHistoryPage()
    }

}