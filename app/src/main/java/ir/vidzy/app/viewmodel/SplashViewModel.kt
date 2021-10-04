package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.viewModelScope
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import kotlinx.coroutines.launch

class SplashViewModel @ViewModelInject constructor(
    private val updateRepositoryUseCases: UpdateRepositoryUseCases
) : BaseViewModel() {


     fun resetUpdateCheckFlag() {
         viewModelScope.launch {
             updateRepositoryUseCases.resetCheckUpdateFlag()
         }
    }

}