package ir.vidzy.tv

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.general.RefreshBannersAtStartupUseCase
import ir.vidzy.domain.usecase.profile.UpdateUserProfileUseCase
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase
) : BaseViewModel<MainViewModel.State, MainViewModel.Event>(State()) {

    data class State(
        val loading: Boolean = false
    )

    sealed interface Event

    fun onLaunch() {
        refreshBannersAtStartup()
        updateProfile()
    }

    private fun refreshBannersAtStartup() {
        viewModelScope.launch {
            refreshBannersAtStartupUseCase()
        }
    }

    private fun updateProfile() {
        viewModelScope.launch {
            when (updateUserProfileUseCase()) {
                is Result.Success -> {}
                is Result.Error -> {}
            }
        }
    }

}
