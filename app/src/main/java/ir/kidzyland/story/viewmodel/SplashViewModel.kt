package ir.kidzyland.story.viewmodel

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.UpdateRepositoryUseCases
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    fun isOnBoardingPageHasShown() = profileRepositoryUseCase.isOnBoardingPageHasShown()

    fun setOnBoardingPageHasShown(shown: Boolean) {
        profileRepositoryUseCase.setOnBoardingPageHasShown(shown)
    }

    fun resetUpdateCheckFlag() {
        viewModelScope.launch {
            updateRepositoryUseCases.resetCheckUpdateFlag()
        }
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}