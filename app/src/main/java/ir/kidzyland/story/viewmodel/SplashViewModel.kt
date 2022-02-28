package ir.kidzyland.story.viewmodel

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.UpdateRepositoryUseCases
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val updateRepositoryUseCases: UpdateRepositoryUseCases
) : BaseViewModel() {


    fun resetUpdateCheckFlag() {
        viewModelScope.launch {
            updateRepositoryUseCases.resetCheckUpdateFlag()
        }
    }

}