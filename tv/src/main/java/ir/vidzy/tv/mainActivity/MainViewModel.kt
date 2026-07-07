package ir.vidzy.tv.mainActivity

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.RemoteConfigInfo
import ir.vidzy.domain.usecase.general.GetRemoteConfigUseCase
import ir.vidzy.domain.usecase.general.RefreshBannersAtStartupUseCase
import ir.vidzy.domain.usecase.profile.UpdateUserProfileUseCase
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel
@Inject
constructor(
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : BaseViewModel<MainViewModel.State, MainViewModel.Event>(State()) {

    data class State(
        val updateReadyState: UiState<RemoteConfigInfo> = UiState.NotLoaded,
        val appAccessEnabled: Boolean = true
    )

    sealed interface Event

    fun goneUpdateDialog() {
        setState {
            copy(
                updateReadyState =
                    UiState.Data(currentState.updateReadyState.data!!.copy(isUpdateReady = false))
            )
        }
    }

    fun onLaunch() {
        refreshBannersAtStartup()
        updateProfile()
        getRemoteConfig()
    }

    private fun refreshBannersAtStartup() {
        viewModelScope.launch { refreshBannersAtStartupUseCase() }
    }

    private fun updateProfile() {
        viewModelScope.launch {
            when (updateUserProfileUseCase()) {
                is Result.Success -> {}
                is Result.Error -> {}
            }
        }
    }

    private fun getRemoteConfig() {
        loadResult(
            state = currentState.updateReadyState,
            call = { getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR) },
            result = {
                setState { copy(updateReadyState = it) }
                it.onData { data ->
                    setState {
                        copy(appAccessEnabled = data.appAccessEnabled)
                    }
                }
                it.onError { e ->
                    setState {
                        copy(
                            updateReadyState = UiState.Error(e.error),
                            appAccessEnabled = true
                        )
                    }
                }
            },
        )
    }
}
