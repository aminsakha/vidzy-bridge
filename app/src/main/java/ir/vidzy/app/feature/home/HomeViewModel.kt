package ir.vidzy.app.feature.home

import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.home.HomeContract.Action
import ir.vidzy.app.feature.home.HomeContract.Effect
import ir.vidzy.app.feature.home.HomeContract.State
import ir.vidzy.app.model.toPresentation
import ir.vidzy.core.domain.DataError
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.home.*
import ir.vidzy.domain.usecase.general.RefreshBannersAtStartupUseCase
import ir.vidzy.domain.usecase.home.GetHomeBannersUseCase
import ir.vidzy.domain.usecase.home.GetHomeSectionsUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionOfUserInfoUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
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
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getActiveSubscriptionOfUserInfoUseCase: GetActiveSubscriptionOfUserInfoUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<State, Action, Effect>(initialUiState = State()) {

    private var contentJob: Job? = null
    private var subscriptionJob: Job? = null

    init {
        loadContent(LoadType.INITIAL)
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.ScreenResumed -> loadSubscriptionStatus()
            Action.Refresh -> loadContent(LoadType.REFRESH)
            Action.Retry -> loadContent(LoadType.RETRY)
            Action.BuySubscriptionClicked -> onBuySubscriptionClicked()
            is Action.BannerClicked -> onBannerClicked(action.banner)
            is Action.CharacterClicked -> onCharacterClicked(action.entity)
            is Action.ThumbnailClicked -> onThumbnailClicked(action.section, action.entity)
            is Action.ShowMoreClicked -> onShowMoreClicked(action.section)
        }
    }

    private fun loadContent(loadType: LoadType) {
        if (contentJob?.isActive == true) return

        updateUiState {
            copy(
                isRetrying = true,
            )
        }

        contentJob =
            viewModelScope.launch {
                val (bannerOutcome, sectionOutcome) =
                    coroutineScope {
                        val banners =
                            async {
                                loadBanners(shouldRefresh = loadType != LoadType.INITIAL)
                            }
                        val sections = async { loadHomeSections() }
                        banners.await() to sections.await()
                    }

                val hasRequestFailure =
                    bannerOutcome.error != null || sectionOutcome.error != null


                Log.d(
                    TAG,
                    "Home load state: " +
                            "loadType=$loadType, " +
                            "hasRequestFailure=$hasRequestFailure, " +
                            "bannerFailed=${bannerOutcome.error != null}, " +
                            "sectionFailed=${sectionOutcome.error != null}, "

                )
                updateUiState {
                    copy(
                        banners = bannerOutcome.data.orEmpty(),
                        sections = sectionOutcome.data.orEmpty(),
                        isInitialLoading = false,
                        isRefreshing = false,
                        isRetrying = false,
                        shouldShowFailure = hasRequestFailure,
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
        } catch (_: Exception) {
            BannerOutcome(error = LegacyError.Unknown)
        }
    }

    private suspend fun loadHomeSections(): HomeSectionOutcome =
        try {
            when (val result = getHomeSectionsUseCase()) {
                is CoreResult.Success -> {
                    Log.d(TAG, "Home sections loaded successfully: count=${result.data.size}")
                    HomeSectionOutcome(data = result.data)
                }

                is CoreResult.Failure -> {
                    Log.e(TAG, "Failed to load home sections: error=${result.error}")
                    HomeSectionOutcome(error = result.error)
                }
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Unexpected exception while loading home sections", exception)
            HomeSectionOutcome(error = DataError.Network.UNKNOWN)
        }

    private companion object {
        const val TAG = "HomeViewModel"
    }

    private enum class LoadType {
        INITIAL,
        REFRESH,
        RETRY,
    }

    private fun loadSubscriptionStatus() {
        subscriptionJob?.cancel()
        updateUiState { copy(showBuySubscriptionButton = false) }
        subscriptionJob = viewModelScope.launch {
            getUserProfileUseCase()
                .distinctUntilChangedBy { user -> user?.let { it.ssoId to it.isAuthorized } }
                .collectLatest { user ->
                    updateUiState { copy(showBuySubscriptionButton = false) }
                    val showBuyButton = when {
                        user == null -> true
                        user.isAuthorized -> false
                        else -> when (val result = getActiveSubscriptionOfUserInfoUseCase()) {
                            is LegacyResult.Success -> !result.data.toPresentation().hasSubscription()
                            is LegacyResult.Error ->
                                result.error == LegacyError.EmptyResult || result.error == LegacyError.Unknown
                        }
                    }
                    updateUiState { copy(showBuySubscriptionButton = showBuyButton) }
                }
        }
    }

    private fun onBuySubscriptionClicked() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.HOME))
        emitSideEffect(Effect.NavigateToSubscription)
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

    private data class HomeSectionOutcome(
        val data: List<HomeSection>? = null,
        val error: DataError.Network? = null,
    )
}
