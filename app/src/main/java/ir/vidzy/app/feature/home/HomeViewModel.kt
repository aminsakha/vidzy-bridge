package ir.vidzy.app.feature.home

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.home.HomeContract.Action
import ir.vidzy.app.feature.home.HomeContract.Effect
import ir.vidzy.app.feature.home.HomeContract.State
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.core.domain.DataError
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.home.*
import ir.vidzy.domain.usecase.general.RefreshBannersAtStartupUseCase
import ir.vidzy.domain.usecase.home.GetHomeBannersUseCase
import ir.vidzy.domain.usecase.home.GetHomeSectionsUseCase
import kotlinx.coroutines.*
import javax.inject.Inject
import ir.vidzy.core.domain.Result as CoreResult
import ir.vidzy.domain.base.Error as LegacyError
import ir.vidzy.domain.base.Result as LegacyResult

@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val getHomeBannersUseCase: GetHomeBannersUseCase,
    private val getHomeSectionsUseCase: GetHomeSectionsUseCase,
    private val refreshBannersAtStartupUseCase: RefreshBannersAtStartupUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<State, Action, Effect>(initialUiState = State()) {

    private var contentJob: Job? = null

    init {
        loadContent(isPullRefresh = false)
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.Refresh -> loadContent(isPullRefresh = true)
            is Action.BannerClicked -> onBannerClicked(action.banner)
            is Action.CharacterClicked -> onCharacterClicked(action.entity)
            is Action.ThumbnailClicked -> onThumbnailClicked(action.section, action.entity)
            is Action.ShowMoreClicked -> onShowMoreClicked(action.section)
        }
    }

    private fun loadContent(isPullRefresh: Boolean) {
        if (contentJob?.isActive == true) return

        updateUiState {
            copy(
                isInitialLoading = !isPullRefresh && banners.isEmpty() && sections.isEmpty(),
                isRefreshing = isPullRefresh,
            )
        }

        contentJob =
            viewModelScope.launch {
                val (bannerOutcome, sectionOutcome) =
                    coroutineScope {
                        val banners = async { loadBanners(shouldRefresh = isPullRefresh) }
                        val sections = async { loadSections() }
                        banners.await() to sections.await()
                    }

                val currentState = uiState.value
                val updatedBanners = bannerOutcome.data ?: currentState.banners
                val updatedSections = sectionOutcome.data ?: currentState.sections
                val hasRequestFailure =
                    bannerOutcome.error != null || sectionOutcome.error != null
                val bothRequestsFailed =
                    bannerOutcome.error != null && sectionOutcome.error != null
                val showInitialLoadError =
                    hasRequestFailure && updatedBanners.isEmpty() && updatedSections.isEmpty()

                updateUiState {
                    copy(
                        banners = updatedBanners,
                        sections = updatedSections,
                        isInitialLoading = false,
                        isRefreshing = false,
                        showInitialLoadError = showInitialLoadError,
                    )
                }

                if (bothRequestsFailed && !showInitialLoadError) {
                    emitSideEffect(
                        Effect.ShowError(
                            sectionOutcome.error.toUiText(),
                        )
                    )
                }
            }
    }

    private suspend fun loadBanners(shouldRefresh: Boolean): BannerOutcome {
        return try {
            if (shouldRefresh) {
                when (val refreshResult = refreshBannersAtStartupUseCase()) {
                    is LegacyResult.Success -> Unit
                    is LegacyResult.Error -> return BannerOutcome(error = refreshResult.error)
                }
            }

            BannerOutcome(data = getHomeBannersUseCase())
        }  catch (_: Exception) {
            BannerOutcome(error = LegacyError.Unknown)
        }
    }

    private suspend fun loadSections(): SectionOutcome =
        try {
            when (val result = getHomeSectionsUseCase()) {
                is CoreResult.Success -> SectionOutcome(data = result.data)
                is CoreResult.Failure -> SectionOutcome(error = result.error)
            }
        }  catch (_: Exception) {
            SectionOutcome(error = DataError.Network.UNKNOWN)
        }

    private fun onBannerClicked(banner: HomeProduct) {
        val link = banner.link?.takeIf { it.isNotBlank() } ?: return
        sendEventUseCase(
            AppAnalyticsEvents.BannerClick(
                bannerInfo = link,
                sourceScreen = SourceScreens.HOME,
            )
        )
        emitSideEffect(Effect.NavigateToBanner(link))
    }

    private fun onCharacterClicked(entity: HomeSectionEntity) {
        emitSideEffect(Effect.NavigateToCharacter(entity.title))
    }

    private fun onThumbnailClicked(
        section: HomeSection,
        entity: HomeSectionEntity,
    ) {
        when (section.type) {
            HomeSectionType.Film -> {
                sendVideoDetailEvent(entity, section.type)
                emitSideEffect(Effect.NavigateToFilm(entity.entityId))
            }

            HomeSectionType.Serial -> {
                sendEventUseCase(
                    AppAnalyticsEvents.ContentSeasonView(
                        contentTitle = entity.title,
                        sourceScreen = SourceScreens.HOME,
                    )
                )
                emitSideEffect(Effect.NavigateToSerial(entity.entityId))
            }

            HomeSectionType.Content -> {
                sendVideoDetailEvent(entity, section.type)
                emitSideEffect(Effect.NavigateToContent(entity.entityId))
            }

            HomeSectionType.Character,
            HomeSectionType.Unknown,
            -> Unit
        }
    }

    private fun sendVideoDetailEvent(
        entity: HomeSectionEntity,
        sectionType: HomeSectionType,
    ) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = entity.title,
                contentType = sectionType.name.lowercase(),
                sourceScreen = SourceScreens.HOME,
            )
        )
    }

    private fun onShowMoreClicked(section: HomeSection) {
        if (!section.showMore) return

        sendEventUseCase(AppAnalyticsEvents.CategoryMoreClick(section.title))
        when (section.type) {
            HomeSectionType.Film -> emitSideEffect(Effect.NavigateToFilms)
            HomeSectionType.Serial -> emitSideEffect(Effect.NavigateToSerials)
            HomeSectionType.Content -> {
                if (section.tagName.isNullOrBlank() && section.typeId.isBlank()) return
                emitSideEffect(
                    Effect.NavigateToContentList(
                        typeId = section.typeId,
                        tagName = section.tagName,
                    )
                )
            }

            HomeSectionType.Character,
            HomeSectionType.Unknown,
            -> Unit
        }
    }

    private data class BannerOutcome(
        val data: List<HomeProduct>? = null,
        val error: LegacyError? = null,
    )

    private data class SectionOutcome(
        val data: List<HomeSection>? = null,
        val error: DataError.Network? = null,
    )
}
