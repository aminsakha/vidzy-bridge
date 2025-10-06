package ir.vidzy.app.viewmodel

import UiState
import androidx.lifecycle.LiveData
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
) : BaseViewModel() {

    private val _purchasesHistoryState =
        MutableLiveData<UiState<List<PurchaseHistoryModel>>>()
    val purchasesHistoryState: LiveData<UiState<List<PurchaseHistoryModel>>> =
        _purchasesHistoryState


    init {
        enterPurchaseHistoryPage()
        getUserSubscriptionHistory()
    }


    fun getUserSubscriptionHistory() {

        if (_purchasesHistoryState.value?.isLoading() == true)
            return

        _purchasesHistoryState.value = UiState.Loading
        viewModelScope.launch {
            when (val result =
                subscriptionRepositoryUseCase.getUserSubscriptionHistory()) {
                is Result.Success -> {
                    _purchasesHistoryState.value =
                        UiState.Data(result.data.map { item -> item.toPresentation() })
                }

                is Result.Error -> {
                    _purchasesHistoryState.value = UiState.Error(result.error)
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