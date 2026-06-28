package ir.vidzy.app.feature.profile.ui

import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.R
import ir.vidzy.app.feature.profile.ui.ProfileContract.Action
import ir.vidzy.app.feature.profile.ui.ProfileContract.DialogState
import ir.vidzy.app.feature.profile.ui.ProfileContract.Effect
import ir.vidzy.app.feature.profile.ui.ProfileContract.FavouritesState
import ir.vidzy.app.feature.profile.ui.ProfileContract.PageState
import ir.vidzy.app.feature.profile.ui.ProfileContract.State
import ir.vidzy.app.feature.profile.ui.ProfileContract.SubscriptionState
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.*
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.authentication.LogoutUseCase
import ir.vidzy.domain.usecase.authentication.SwitchAuthorizedChildUseCase
import ir.vidzy.domain.usecase.favorite.GetFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import ir.vidzy.domain.usecase.general.ReadMusicStateUseCase
import ir.vidzy.domain.usecase.general.SetMusicStateUseCase
import ir.vidzy.domain.usecase.profile.GetAuthorizedChildrenUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ProfileViewModel
@Inject
constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val switchAuthorizedChildUseCase: SwitchAuthorizedChildUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getActiveSubscriptionUseCase: GetActiveSubscriptionUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val readMusicStateUseCase: ReadMusicStateUseCase,
    private val setMusicStateUseCase: SetMusicStateUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<State, Action, Effect>(initialUiState = State()) {

    private var profileJob: Job? = null
    private var favouritesJob: Job? = null
    private var subscriptionJob: Job? = null
    private var subscriptionTimerJob: Job? = null
    private var deviceId: String? = null

    init {
        loadFirebaseToken()
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.Resumed -> onResumed()
            Action.LoginClicked -> emitSideEffect(Effect.NavigateToLogin)
            Action.MoreOptionsClicked -> showDialog(DialogState.MoreOptions)
            Action.DialogDismissed -> dismissDialog()
            Action.LogoutClicked -> showDialog(DialogState.Logout)
            Action.LogoutConfirmed -> {
                dismissDialog()
                logout()
            }
            Action.AboutClicked -> {
                dismissDialog()
                emitSideEffect(Effect.NavigateToAbout)
            }
            Action.PrivacyClicked -> {
                dismissDialog()
                emitSideEffect(Effect.NavigateToPrivacy)
            }
            Action.MusicClicked -> toggleMusic()
            Action.BuySubscriptionClicked -> showSubscription()
            Action.MoreFavouritesClicked -> emitSideEffect(Effect.NavigateToFavourites)
            Action.ToggleChildrenClicked -> toggleChildren()
            is Action.ChildClicked -> onChildClicked(action.child)
            is Action.SwitchChildConfirmed -> switchAuthorizedChild(action.ssoId)
            is Action.FavouriteClicked -> openFavouriteVideo(action.video)
            is Action.RemoveFavouriteClicked ->
                showDialog(DialogState.RemoveFavourite(action.video))
            is Action.RemoveFavouriteConfirmed -> {
                dismissDialog()
                removeFromFavourites(action.video)
            }
        }
    }

    private fun showDialog(dialogState: DialogState) {
        updateUiState { copy(dialogState = dialogState) }
    }

    private fun dismissDialog() {
        updateUiState { copy(dialogState = null) }
    }

    private fun onResumed() {
        loadProfile()
        initializeMusicState()
        loadFavourites()
    }

    private fun loadFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                deviceId = task.result
            }
        }
    }

    private fun loadProfile() {
        profileJob?.cancel()
        profileJob =
            getUserProfileUseCase()
                .onEach { profile ->
                    if (profile == null) {
                        clearLoggedOutState()
                        return@onEach
                    }

                    val user = profile.toPresentation()
                    updateUiState {
                        copy(
                            pageState = user.toPageState(),
                            user = user,
                            phoneNumber = profile.phoneNumber.orEmpty(),
                        )
                    }
                    updateActiveSubscriptionStatus(profile.isAuthorized)
                }
                .launchIn(viewModelScope)
    }

    private fun UserUiModel.toPageState(): PageState =
        when {
            isParentLoggedIn() -> PageState.ParentLoggedIn
            isChildLoggedIn() -> PageState.ChildLoggedIn
            else -> PageState.NotLoggedIn
        }

    private fun clearLoggedOutState() {
        subscriptionJob?.cancel()
        subscriptionTimerJob?.cancel()
        updateUiState {
            copy(
                pageState = PageState.NotLoggedIn,
                user = null,
                phoneNumber = "",
                childrenExpanded = false,
                children = emptyList(),
                areChildrenLoading = false,
                showChildrenEmpty = false,
                subscriptionState = SubscriptionState.Hidden,
            )
        }
    }

    private fun initializeMusicState() {
        val isMuted = readMusicStateUseCase()
        updateUiState { copy(isMusicMuted = isMuted) }
        emitSideEffect(Effect.InitializeMusic(isMuted))
    }

    private fun toggleMusic() {
        val isMuted = !uiState.value.isMusicMuted
        setMusicStateUseCase(isMuted)
        updateUiState { copy(isMusicMuted = isMuted) }
        emitSideEffect(Effect.SetMusicMuted(isMuted))
    }

    private fun loadFavourites() {
        favouritesJob?.cancel()
        updateUiState { copy(favouritesState = FavouritesState.Loading) }
        favouritesJob =
            viewModelScope.launch {
                when (val result = getFavoritesUseCase(pageNum = 1, pageSize = 3)) {
                    is Result.Success -> showFavourites(result.data)

                    is Result.Error -> {
                        if (result.error == Error.EmptyResult) {
                            showFavourites(emptyList())
                        } else if (uiState.value.favouritesState == FavouritesState.Loading) {
                            updateUiState { copy(favouritesState = FavouritesState.Empty) }
                        }
                    }
                }
            }
    }

    private fun showFavourites(favourites: List<Video>) {
        updateUiState {
            copy(
                favouritesState =
                    if (favourites.isEmpty()) FavouritesState.Empty else FavouritesState.Data,
                favourites = favourites,
            )
        }
    }

    private fun clearFavourites() {
        updateUiState { copy(favouritesState = FavouritesState.Empty, favourites = emptyList()) }
    }

    private fun removeFromFavourites(video: Video) {
        if (uiState.value.isBlockingLoading) return

        updateUiState { copy(isBlockingLoading = true) }
        viewModelScope.launch {
            when (val result = removeFromFavoritesUseCase(video.entityId, video.postId)) {
                is Result.Success -> {
                    updateUiState { copy(isBlockingLoading = false) }
                    sendRemoveFavoriteEvent(video.name, video.type.name.lowercase())
                    emitSideEffect(
                        Effect.ShowMessage(UiText.StringResource(R.string.video_remove_from_favourite))
                    )
                    loadFavourites()
                }

                is Result.Error -> {
                    updateUiState { copy(isBlockingLoading = false) }
                    emitSideEffect(Effect.ShowError(result.error.toUiText()))
                }
            }
        }
    }

    private fun toggleChildren() {
        val currentState = uiState.value
        if (currentState.pageState != PageState.ChildLoggedIn || currentState.isBlockingLoading) {
            return
        }

        if (currentState.childrenExpanded) {
            updateUiState {
                copy(
                    childrenExpanded = false,
                    areChildrenLoading = false,
                    showChildrenEmpty = false,
                )
            }
        } else {
            updateUiState {
                copy(
                    childrenExpanded = true,
                    areChildrenLoading = false,
                    showChildrenEmpty = false,
                )
            }
            loadAuthorizedChildren()
        }
    }

    private fun loadAuthorizedChildren() {
        if (uiState.value.areChildrenLoading) return

        updateUiState {
            copy(
                areChildrenLoading = true,
                showChildrenEmpty = false,
                children = emptyList(),
            )
        }
        viewModelScope.launch {
            when (val result = getAuthorizedChildrenUseCase()) {
                is Result.Success -> {
                    val currentChildSsoId = uiState.value.user?.ssoId
                    val children =
                        result.data
                            .map(User::toPresentation)
                            .filter { it.ssoId != currentChildSsoId }
                    updateUiState {
                        copy(
                            areChildrenLoading = false,
                            children = children,
                            showChildrenEmpty = children.isEmpty(),
                        )
                    }
                }

                is Result.Error -> {
                    updateUiState {
                        copy(
                            areChildrenLoading = false,
                            children = emptyList(),
                            showChildrenEmpty = result.error == Error.EmptyResult,
                        )
                    }
                    if (result.error != Error.EmptyResult) {
                        emitSideEffect(Effect.ShowError(result.error.toUiText()))
                    }
                }
            }
        }
    }

    private fun onChildClicked(child: UserUiModel) {
        if (uiState.value.isBlockingLoading) return

        sendEventUseCase(AppAnalyticsEvents.SelectChild(SourceScreens.PROFILE))
        showDialog(DialogState.SwitchChild(child))
    }

    private fun switchAuthorizedChild(ssoId: Long) {
        if (uiState.value.isBlockingLoading) return

        dismissDialog()
        updateUiState { copy(isBlockingLoading = true) }
        favouritesJob?.cancel()
        viewModelScope.launch {
            when (val result = switchAuthorizedChildUseCase(ssoId, deviceId)) {
                is Result.Success -> {
                    clearFavourites()
                    sendSwitchProfileEvent(isSuccess = true)
                    updateUiState {
                        copy(
                            isBlockingLoading = false,
                            childrenExpanded = false,
                            children = emptyList(),
                            areChildrenLoading = false,
                            showChildrenEmpty = false,
                        )
                    }
                    loadProfile()
                    loadFavourites()
                    emitSideEffect(Effect.NotifyUserSwitched)
                }

                is Result.Error -> {
                    updateUiState { copy(isBlockingLoading = false) }
                    sendSwitchProfileEvent(
                        isSuccess = false,
                        errorMessage = result.error.message.orEmpty(),
                    )
                    emitSideEffect(Effect.ShowError(result.error.toUiText()))
                }
            }
        }
    }

    private fun logout() {
        if (uiState.value.isBlockingLoading) return

        updateUiState { copy(isBlockingLoading = true) }
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = logoutUseCase()) {
                is Result.Success -> {
                    withContext(Dispatchers.Main) {
                        updateUiState { copy(isBlockingLoading = false) }
                        emitSideEffect(Effect.RestartApp)
                    }
                }

                is Result.Error -> {
                    withContext(Dispatchers.Main) {
                        updateUiState { copy(isBlockingLoading = false) }
                        emitSideEffect(Effect.ShowError(result.error.toUiText()))
                    }
                }
            }
        }
    }

    private fun showSubscription() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.PROFILE))
        emitSideEffect(Effect.NavigateToSubscription)
    }

    private fun openFavouriteVideo(video: Video) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = video.name,
                contentType = video.type.name.lowercase(),
                sourceScreen = SourceScreens.PROFILE,
            )
        )
        emitSideEffect(Effect.NavigateToVideo(video))
    }

    private fun updateActiveSubscriptionStatus(isAuthorized: Boolean) {
        subscriptionJob?.cancel()
        subscriptionTimerJob?.cancel()

        if (isAuthorized) {
            updateUiState { copy(subscriptionState = SubscriptionState.ZypodCollaboration) }
            return
        }

        updateUiState { copy(subscriptionState = SubscriptionState.WithoutSubscription) }
        subscriptionJob =
            getActiveSubscriptionUseCase(needUpdate = true)
                .onEach { result ->
                    when (result) {
                        is Result.Success -> {
                            val subscription = result.data.toPresentation()
                            if (subscription.hasSubscription()) {
                                val remainingSeconds = result.data.remained / 1000
                                updateUiState {
                                    copy(
                                        subscriptionState =
                                            SubscriptionState.Active(
                                                name = subscription.name,
                                                remainingTime = remainingSeconds.toFormattedTime(),
                                            )
                                    )
                                }
                                startSubscriptionTimer(
                                    name = subscription.name,
                                    seconds = remainingSeconds,
                                )
                            } else {
                                subscriptionTimerJob?.cancel()
                                updateUiState {
                                    copy(subscriptionState = SubscriptionState.WithoutSubscription)
                                }
                            }
                        }

                        is Result.Error -> {
                            if (result.error == Error.EmptyResult) {
                                updateUiState {
                                    copy(subscriptionState = SubscriptionState.WithoutSubscription)
                                }
                            }
                        }
                    }
                }
                .launchIn(viewModelScope)
    }

    private fun startSubscriptionTimer(name: String, seconds: Long) {
        subscriptionTimerJob?.cancel()
        subscriptionTimerJob =
            viewModelScope.launch {
                var remaining = seconds
                while (remaining >= 0) {
                    val formattedTime = remaining.toFormattedTime()
                    if (formattedTime.isPositive()) {
                        updateUiState {
                            copy(
                                subscriptionState =
                                    SubscriptionState.Active(
                                        name = name,
                                        remainingTime = formattedTime,
                                    )
                            )
                        }
                    } else {
                        updateUiState {
                            copy(subscriptionState = SubscriptionState.WithoutSubscription)
                        }
                    }
                    delay(1000.milliseconds)
                    remaining--
                }
            }
    }

    private fun Long.toFormattedTime(): FormattedTimeUiModel {
        val safeSeconds = coerceAtLeast(0)
        val day = TimeUnit.SECONDS.toDays(safeSeconds).toInt()
        val hour = TimeUnit.SECONDS.toHours(safeSeconds) - day * 24L
        val minute =
            TimeUnit.SECONDS.toMinutes(safeSeconds) - TimeUnit.SECONDS.toHours(safeSeconds) * 60
        val second =
            TimeUnit.SECONDS.toSeconds(safeSeconds) -
                TimeUnit.SECONDS.toMinutes(safeSeconds) * 60

        return FormattedTimeUiModel(day = day, hour = hour, minute = minute, seconds = second)
    }

    private fun sendSwitchProfileEvent(isSuccess: Boolean, errorMessage: String = "") {
        sendEventUseCase(
            AppAnalyticsEvents.ProfileSwitch(
                sourceScreen = SourceScreens.PROFILE,
                isSuccess = isSuccess,
                errorMessage = errorMessage,
            )
        )
    }

    private fun sendRemoveFavoriteEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.FavoriteRemove(
                contentTitle = contentTitle,
                contentType = contentType,
            )
        )
    }
}
