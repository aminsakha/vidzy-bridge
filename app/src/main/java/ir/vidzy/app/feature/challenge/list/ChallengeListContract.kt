package ir.vidzy.app.feature.challenge.list

import ir.vidzy.app.model.ChallengeBannerUiModel
import ir.vidzy.app.model.ChallengeUiModel

object ChallengeListContract {

    data class State(
        val challenges: List<ChallengeUiModel> = emptyList(),
        val banner: ChallengeBannerUiModel? = null,
        val screenState: ScreenState = ScreenState.Loading,
    )

    enum class ScreenState {
        Loading,
        Error,
        Empty,
        Success,
    }

    sealed interface Action {
        data object ScreenResumed : Action

        data object RetryClicked : Action

        data class ChallengeClicked(val challenge: ChallengeUiModel) : Action
    }

    sealed interface Effect {
        data class NavigateToChallenge(val challenge: ChallengeUiModel) : Effect
    }
}
