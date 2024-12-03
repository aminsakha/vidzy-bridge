package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PurchaseHistoryViewmodel @Inject constructor(private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase) :
    BaseViewModel() {


    val userPurchaseHistoryList: MutableLiveData<MutableList<PurchaseHistory>> =
        MutableLiveData()

    init {
        getUserSubscriptionHistory()
    }


    fun getUserSubscriptionHistory() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.getUserSubscriptionHistory()) {
                is Result.Success -> {
                    userPurchaseHistoryList.value = result.data.toMutableList()
                }

                is Result.Error -> {
                    Logger.d("getUserSubscriptionHistory", " error is : ${result.error}")
                    userPurchaseHistoryList.value = arrayListOf()
                }
            }
        }
    }

}