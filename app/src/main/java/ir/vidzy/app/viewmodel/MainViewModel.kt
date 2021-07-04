package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.UserModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import kotlinx.coroutines.launch

class MainViewModel @ViewModelInject constructor(private val profileRepositoryUseCase: ProfileRepositoryUseCase) :
    BaseViewModel() {

    val profileUpdated : MutableLiveData<UserModel> = MutableLiveData()

    init {
        // set initial value
        profileUpdated.value = UserModel(0, null, null, 0)
    }


    fun getProfile() {
        viewModelScope.launch {
            when(val result = profileRepositoryUseCase.getProfile()) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    notLoggedIn.value = true
                }
            }
        }
    }



}