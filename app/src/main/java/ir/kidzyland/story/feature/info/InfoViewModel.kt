package ir.kidzyland.story.feature.info

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.base_info.GetAboutUsContentUseCase
import ir.kidzyland.domain.usecases.base_info.GetPrivacyPolicyContentUseCase
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InfoViewModel
@Inject
constructor(
    private val getAboutUsContentUseCase: GetAboutUsContentUseCase,
    private val getPrivacyPolicyContentUseCase: GetPrivacyPolicyContentUseCase,
) : MviViewModel<InfoContract.State, InfoContract.Action, InfoContract.Effect>(
    initialUiState = InfoContract.State()
) {
    override fun onAction(action: InfoContract.Action) {
        when (action) {
            is InfoContract.Action.PageRequested -> loadPage(action.pageType)
            InfoContract.Action.RetryClicked -> uiState.value.pageType?.let(::loadPage)
            InfoContract.Action.BackClicked ->
                emitSideEffect(InfoContract.Effect.NavigateBack)
        }
    }

    private fun loadPage(pageType: InfoPageType) {
        val currentState = uiState.value
        if (
            currentState.pageType == pageType &&
            (currentState.isLoading || currentState.content.isNotEmpty())
        ) {
            return
        }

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
}
