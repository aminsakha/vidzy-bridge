package ir.vidzy.app.feature.challenge.list

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.challenge.GetAllChallengesUseCase
import ir.vidzy.domain.usecase.challenge.GetChallengeBannerUseCase
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class ChallengeListViewModel
@Inject
constructor(
    private val getAllChallengesUseCase: GetAllChallengesUseCase,
    private val getChallengeBannerUseCase: GetChallengeBannerUseCase,
) : MviViewModel<ChallengeListContract.State, ChallengeListContract.Action, ChallengeListContract.Effect>(initialUiState = ChallengeListContract.State()) {

    init {
        loadContent()
    }

    override fun onAction(action: ChallengeListContract.Action) {
        when (action) {
            ChallengeListContract.Action.ScreenResumed -> loadContent()
            ChallengeListContract.Action.RetryClicked -> loadContent()

            is ChallengeListContract.Action.ChallengeClicked ->
                emitSideEffect(ChallengeListContract.Effect.NavigateToChallenge(action.challenge))
        }
    }

    private fun loadContent() {
        updateUiState { copy(screenState = ChallengeListContract.ScreenState.Loading) }

        viewModelScope.launch {
            coroutineScope {
                val bannerDeferred = async { getChallengeBannerUseCase(BuildConfig.FLAVOR) }
                val challengesDeferred = async { getAllChallengesUseCase() }
                val bannerResult = bannerDeferred.await()
                val challengesResult = challengesDeferred.await()
                val banner =
                    when (bannerResult) {
                        is Result.Success -> bannerResult.data.toPresentation()
                        is Result.Error -> null
                    }
                val challenges =
                    when (challengesResult) {
                        is Result.Success -> challengesResult.data.map { it.toPresentation() }
                        is Result.Error -> emptyList()
                    }
                val screenState =
                    when {
                        bannerResult is Result.Error || challengesResult is Result.Error ->
                            ChallengeListContract.ScreenState.Error

                        challenges.isEmpty() -> ChallengeListContract.ScreenState.Empty
                        else -> ChallengeListContract.ScreenState.Success
                    }

                updateUiState {
                    copy(
                        challenges = challenges,
                        banner = banner,
                        screenState = screenState,
                    )
                }
            }
        }
    }
}
