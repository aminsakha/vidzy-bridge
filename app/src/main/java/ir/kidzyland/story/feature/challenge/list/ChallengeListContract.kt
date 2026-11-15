package ir.kidzyland.story.feature.challenge.list

import ir.kidzyland.domain.models.Banner

object ChallengeListContract {
    data class State(
        val banner: Banner? = null,
        val isFeatureEnabled: Boolean? = true,
    )

    enum class ContentState { Loading, Error, Content }

    sealed interface Action {
        data object BackClicked : Action
        data class ChallengeClicked(val challengeId: Long) : Action
        data class BannerClicked(val link: String) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToChallenge(val challengeId: Long) : Effect
        data class OpenBannerLink(val link: String) : Effect
    }
}
