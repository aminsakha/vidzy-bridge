package ir.vidzy.tv.mainActivity

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.data.extension.mapResultOrError
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.general.GetRemoteConfigUseCase
import ir.vidzy.domain.usecase.general.RefreshBannersAtStartupUseCase
import ir.vidzy.domain.usecase.profile.UpdateUserProfileUseCase
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import ir.vidzy.tv.mainActivity.model.RemoteConfigInfoUiModel
import ir.vidzy.tv.mainActivity.model.toPresentation
import javax.inject.Inject
import kotlinx.coroutines.launch
import okhttp3.internal.toImmutableList

@HiltViewModel
class MainViewModel
@Inject
constructor(
  private val updateUserProfileUseCase: UpdateUserProfileUseCase,
  private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase,
  private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : BaseViewModel<MainViewModel.State, MainViewModel.Event>(State()) {

  data class State(val updateReadyState: UiState<RemoteConfigInfoUiModel> = UiState.NotLoaded) {
    val featureList = updateReadyState.data?.newFeatures?.toImmutableList() ?: emptyList()
    val isForceUpdate = updateReadyState.data?.isForceUpdate ?: false
  }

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
      call = {
        getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR).mapResultOrError {
          it.toPresentation()
        }
      },
      result = {
        setState { copy(updateReadyState = it) }
        it.onData { data -> setState { copy(updateReadyState = UiState.Data(data)) } }
        it.onError { e -> setState { copy(updateReadyState = UiState.Error(e.error)) } }
      },
    )
  }
}
