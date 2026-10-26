package ir.kidzyland.story.feature.challenge.list

import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.usecases.challenge.GetAllChallengesUseCase
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class ChallengeListViewModel @Inject constructor(
    getAllChallenges: GetAllChallengesUseCase,
) : MviViewModel<ChallengeListContract.State, ChallengeListContract.Action, ChallengeListContract.Effect>(
    ChallengeListContract.State,
) {
    val challenges = flow { emitAll(getAllChallenges(pageSize = 15)) }.cachedIn(viewModelScope)

    override fun onAction(action: ChallengeListContract.Action) {
        when (action) {
            ChallengeListContract.Action.BackClicked -> emitSideEffect(ChallengeListContract.Effect.NavigateBack)
            is ChallengeListContract.Action.ChallengeClicked ->
                emitSideEffect(ChallengeListContract.Effect.NavigateToChallenge(action.challengeId))
        }
    }
}
