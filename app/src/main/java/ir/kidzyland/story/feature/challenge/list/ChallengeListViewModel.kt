package ir.kidzyland.story.feature.challenge.list

import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.domain.usecases.challenge.GetAllChallengesUseCase
import ir.kidzyland.domain.usecases.story.GetBannersUseCase
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChallengeListViewModel @Inject constructor(
    getAllChallenges: GetAllChallengesUseCase,
    getBanners: GetBannersUseCase,
    getRemoteConfig: GetRemoteConfigUseCase,
) : MviViewModel<ChallengeListContract.State, ChallengeListContract.Action, ChallengeListContract.Effect>(
    ChallengeListContract.State(isFeatureEnabled = null),
) {
    val challenges = flow {
        if (uiState.first { it.isFeatureEnabled != null }.isFeatureEnabled == true) {
            emitAll(getAllChallenges(pageSize = 15))
        }
    }.cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            val config = (getRemoteConfig() as? Result.Success)?.data
            val enabled = config?.challengeEnable != false
            updateUiState { copy(isFeatureEnabled = enabled) }
            if (!enabled) return@launch
            val result = getBanners(BannerType.Challenge)
            if (result is Result.Success) updateUiState { copy(banner = result.data.firstOrNull()) }
        }
    }

    override fun onAction(action: ChallengeListContract.Action) {
        when (action) {
            ChallengeListContract.Action.BackClicked -> emitSideEffect(ChallengeListContract.Effect.NavigateBack)
            is ChallengeListContract.Action.ChallengeClicked ->
                emitSideEffect(ChallengeListContract.Effect.NavigateToChallenge(action.challengeId))
            is ChallengeListContract.Action.BannerClicked ->
                emitSideEffect(ChallengeListContract.Effect.OpenBannerLink(action.link))
        }
    }
}
