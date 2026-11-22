package ir.kidzyland.story.feature.info

import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.base_info.GetAboutUsContentUseCase
import ir.kidzyland.domain.usecases.base_info.GetPrivacyPolicyContentUseCase
import ir.kidzyland.story.util.compose.toUiText
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = InfoViewModel.Factory::class)
class InfoViewModel
@AssistedInject
constructor(
    @Assisted private val pageType: InfoPageType,
    private val getAboutUsContentUseCase: GetAboutUsContentUseCase,
    private val getPrivacyPolicyContentUseCase: GetPrivacyPolicyContentUseCase,
) : MviViewModel<InfoContract.State, InfoContract.Action, InfoContract.Effect>(
    initialUiState = InfoContract.State(pageType = pageType),
) {
    init {
        loadPage()
    }

    override fun onAction(action: InfoContract.Action) {
        when (action) {
            InfoContract.Action.RetryClicked -> if (!uiState.value.isLoading) loadPage()
            InfoContract.Action.BackClicked ->
                emitSideEffect(InfoContract.Effect.NavigateBack)
        }
    }

    private fun loadPage() {
        updateUiState {
            copy(
                pageType = pageType,
                content = "",
                isLoading = true,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            val result =
                when (pageType) {
                    InfoPageType.AboutUs -> getAboutUsContentUseCase()
                    InfoPageType.PrivacyPolicy -> getPrivacyPolicyContentUseCase()
                }
            when (result) {
                is Result.Success -> {
                    updateUiState {
                        copy(content = result.data, isLoading = false)
                    }
                }

                is Result.Error -> {
                    updateUiState {
                        copy(isLoading = false, errorMessage = result.error.toUiText())
                    }
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(pageType: InfoPageType): InfoViewModel
    }
}
