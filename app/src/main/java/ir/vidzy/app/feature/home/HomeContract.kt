package ir.vidzy.app.feature.home

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.home.HomeSection
import ir.vidzy.domain.model.home.HomeSectionEntity

object HomeContract {
    data class State(
        val banners: List<HomeProduct> = emptyList(),
        val sections: List<HomeSection> = emptyList(),
        val isInitialLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val isRetrying: Boolean = false,
        val shouldShowFailure: Boolean = false,
        val showBuySubscriptionButton: Boolean = false,
    )

    sealed interface Action {
        data object ScreenResumed : Action

        data object Refresh : Action

        data object Retry : Action

        data object BuySubscriptionClicked : Action

        data class BannerClicked(val banner: HomeProduct) : Action

        data class CharacterClicked(val entity: HomeSectionEntity) : Action

        data class ThumbnailClicked(
            val section: HomeSection,
            val entity: HomeSectionEntity,
        ) : Action

        data class ShowMoreClicked(val section: HomeSection) : Action
    }

    sealed interface Effect {
        data class NavigateToBanner(val link: String) : Effect

        data class NavigateToCharacter(val characterName: String) : Effect

        data class NavigateToFilm(val entityId: Long) : Effect

        data class NavigateToSerial(val entityId: Long) : Effect

        data class NavigateToContent(val entityId: Long) : Effect

        data object NavigateToFilms : Effect

        data object NavigateToSerials : Effect

        data object NavigateToSubscription : Effect

        data class NavigateToContentList(
            val typeId: String,
            val tagName: String?,
        ) : Effect

        data class ShowError(val message: UiText) : Effect
    }
}
