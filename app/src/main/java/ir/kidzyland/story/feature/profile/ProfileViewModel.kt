package ir.kidzyland.story.feature.profile

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.profile.isAuthorizedChild
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.domain.usecases.favorite.GetFavoritesUseCases
import ir.kidzyland.domain.usecases.favorite.SetFavoriteUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.profile.LogOutUseCase
import ir.kidzyland.domain.usecases.profile.UpdateUserProfileUseCase
import ir.kidzyland.domain.usecases.story.GetLastListenedUseCase
import ir.kidzyland.story.feature.profile.ProfileContract.Action
import ir.kidzyland.story.feature.profile.ProfileContract.Confirmation
import ir.kidzyland.story.feature.profile.ProfileContract.Effect
import ir.kidzyland.story.feature.profile.ProfileContract.State
import ir.kidzyland.story.playback.StoryPlaybackController
import ir.kidzyland.story.util.compose.toUiText
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.util.downloader.downloadOwnerId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val isUserLoggedIn: IsUserLoggedInUseCase,
    private val getUserProfile: GetUserProfileUseCase,
    private val updateUserProfile: UpdateUserProfileUseCase,
    private val getFavorites: GetFavoritesUseCases,
    private val setFavorite: SetFavoriteUseCase,
    private val getLastListened: GetLastListenedUseCase,
    private val downloads: DownloadController,
    private val getAuthorizedChildren: GetAuthorizedChildrenUseCase,
    private val loginChild: LoginAuthorizedChildUseCase,
    private val sendEvent: ISendEventUseCase,
    private val logout: LogOutUseCase,
    private val playback: StoryPlaybackController,
) : MviViewModel<State, Action, Effect>(State(isGuest = !isUserLoggedIn())) {

    private var hasEntered = false
    private var profileJob: Job? = null
    private var favoritesJob: Job? = null
    private var listeningJob: Job? = null
    private var accountsJob: Job? = null
    private var deleteFavoriteJob: Job? = null

    init {
        viewModelScope.launch {
            var first = true
            getUserProfile().collect { user ->
                val isGuest = !isUserLoggedIn()
                val old = uiState.value
                if (user == null && !isGuest && old.accountActionInProgress) return@collect
                val changed = old.user?.ssoId != user?.ssoId || old.isGuest != isGuest
                val eligibilityChanged =
                    old.user?.isAuthorizedChild != user?.isAuthorizedChild
                val shouldRefreshProfile = first || changed && (old.user != null || old.isGuest)
                first = false
                if (changed || eligibilityChanged) accountsJob?.cancel()
                if (changed) {
                    profileJob?.cancel()
                    favoritesJob?.cancel()
                    listeningJob?.cancel()
                    deleteFavoriteJob?.cancel()
                    updateUiState {
                        State(isGuest = isGuest, user = user, accountActionInProgress = accountActionInProgress)
                    }
                } else {
                    updateUiState {
                        copy(
                            user = user,
                            profileError = profileError && user == null,
                            authorizedChildren = if (eligibilityChanged) null else authorizedChildren,
                            isChildSelectorExpanded = isChildSelectorExpanded && !eligibilityChanged,
                        )
                    }
                }
                if (isGuest) return@collect
                if (shouldRefreshProfile) refreshProfile()
                if (user != null && changed) {
                    refreshFavorites()
                    refreshListening()
                    updateDownloads()
                }
                if (changed || eligibilityChanged) loadAccounts()
            }
        }
        viewModelScope.launch { downloads.downloads.collect { updateDownloads() } }
    }

    override fun onAction(action: Action) {
        when (action) {
            Action.ReturnedToProfile -> {
                if (hasEntered && uiState.value.user != null) {
                    refreshProfile()
                    refreshFavorites()
                    refreshListening()
                }
                hasEntered = true
            }

            Action.LoginClicked -> {
                if (!uiState.value.accountActionInProgress) emitSideEffect(Effect.NavigateToLogin)
            }
            Action.DownloadsClicked -> emitSideEffect(Effect.NavigateToDownloads)
            Action.FavoritesClicked -> emitSideEffect(Effect.NavigateToFavorites)
            Action.RetryProfile -> refreshProfile()
            Action.RetryDownloads -> viewModelScope.launch { downloads.refreshDownloads() }
            Action.RetryFavorites -> refreshFavorites()
            Action.ChildSelectorClicked -> {
                val state = uiState.value
                if (state.user == null || state.isGuest || state.accountActionInProgress) return
                val expanded = !state.isChildSelectorExpanded
                updateUiState { copy(isChildSelectorExpanded = expanded) }
                if (expanded) loadAccounts()
            }

            is Action.ChildClicked -> {
                val state = uiState.value
                if (!state.isChildSelectorExpanded || state.accountActionInProgress) return
                val child =
                    state.authorizedChildren?.firstOrNull { it.ssoId == action.id } ?: return
                sendEvent(AppAnalyticsEvents.SelectChild(AppAnalyticsEvents.SourceScreens.PROFILE))
                updateUiState { copy(confirmation = Confirmation.SwitchChild(child)) }
            }

            Action.LogoutClicked -> {
                if (uiState.value.accountActionInProgress || !isUserLoggedIn()) return
                updateUiState { copy(isChildSelectorExpanded = false, confirmation = Confirmation.Logout) }
            }

            Action.DismissConfirmation -> updateUiState { copy(confirmation = null) }
            Action.Confirm -> confirm()
            is Action.PlayClicked -> emitSideEffect(
                Effect.NavigateToPlayer(
                    action.id,
                    action.startPositionMs
                )
            )

            is Action.RemoveFavorite -> updateUiState {
                copy(
                    confirmation = Confirmation.Favorite(
                        action.id
                    )
                )
            }

            is Action.RemoveDownload -> {
                val item =
                    uiState.value.downloadedStories?.firstOrNull { it.id == action.id } ?: return
                if (item.status == Status.Queued || item.status == Status.Downloading) {
                    runDownloadCommand(action.id, downloads::removeDownload)
                } else {
                    updateUiState { copy(confirmation = Confirmation.Download(action.id)) }
                }
            }

            is Action.PauseDownload -> runDownloadCommand(action.id, downloads::pauseDownload)
            is Action.ResumeDownload -> runDownloadCommand(action.id, downloads::resumeDownload)
            is Action.RetryDownload -> runDownloadCommand(action.id, downloads::retryDownload)
        }
    }

    private fun refreshProfile() {
        if (profileJob?.isActive == true || uiState.value.accountActionInProgress) return
        updateUiState { copy(profileError = false) }
        profileJob = viewModelScope.launch {
            val result = updateUserProfile()
            val hasProfile = getUserProfile().first() != null
            if (result is Result.Error || !hasProfile) {
                updateUiState { copy(profileError = user == null && !isGuest) }
            }
        }
    }

    private fun refreshFavorites() {
        if (deleteFavoriteJob?.isActive == true) return
        val owner = uiState.value.user?.ssoId ?: return
        favoritesJob?.cancel()
        updateUiState { copy(hasFavoritesError = false) }
        favoritesJob = viewModelScope.launch {
            val result = getFavorites()
            ensureActive()
            updateUiState {
                if (user?.ssoId != owner) return@updateUiState this
                when (result) {
                    is Result.Success -> copy(favoriteStories = result.data, hasFavoritesError = false)
                    is Result.Error -> copy(favoriteStories = null, hasFavoritesError = true)
                }
            }
        }
    }

    private fun refreshListening() {
        val owner = uiState.value.user?.ssoId ?: return
        listeningJob?.cancel()
        updateUiState { copy(lastListenedStories = null) }
        listeningJob = viewModelScope.launch {
            val result = getLastListened()
            updateUiState {
                if (user?.ssoId != owner) return@updateUiState this
                when (result) {
                    is Result.Success -> copy(lastListenedStories = result.data)
                    is Result.Error -> copy(lastListenedStories = emptyList())
                }
            }
        }
    }

    private fun updateDownloads() {
        val result = downloads.downloads.value
        updateUiState {
            val owner = user?.ssoId
            val owned = result?.getOrNull()?.takeIf { owner != null }
                ?.filter { it.id.downloadOwnerId() == owner }
            copy(downloadedStories = owned, hasDownloadsError = result?.isFailure == true)
        }
    }

    private fun loadAccounts() {
        val state = uiState.value
        val owner = state.user?.takeIf { it.isAuthorizedChild }?.ssoId ?: return
        if (!isUserLoggedIn()) {
            accountsJob?.cancel()
            updateUiState {
                copy(
                    authorizedChildren = null,
                    isChildSelectorExpanded = false,
                )
            }
            return
        }
        if (state.accountActionInProgress || state.authorizedChildren != null || accountsJob?.isActive == true) {
            return
        }
        accountsJob = viewModelScope.launch {
            val result = getAuthorizedChildren()
            ensureActive()
            updateUiState {
                if (user?.takeIf { it.isAuthorizedChild }?.ssoId != owner || !isUserLoggedIn()) {
                    return@updateUiState this
                }
                when (result) {
                    is Result.Success -> copy(authorizedChildren = result.data)
                    is Result.Error -> if (result.error == Error.EmptyResult) {
                        copy(authorizedChildren = emptyList())
                    } else {
                        copy(isChildSelectorExpanded = false)
                    }
                }
            }
        }
    }

    private fun changeAccount(change: suspend () -> Result<*>) {
        if (uiState.value.accountActionInProgress) return
        updateUiState { copy(accountActionInProgress = true) }
        viewModelScope.launch {
            try {
                profileJob?.cancelAndJoin()
                favoritesJob?.cancelAndJoin()
                listeningJob?.cancelAndJoin()
                accountsJob?.cancelAndJoin()
                deleteFavoriteJob?.cancelAndJoin()
                val result = downloads.changeProfile {
                    playback.stopAndClear()
                    withContext(NonCancellable) { change() }
                }
                when (result) {
                    is Result.Success -> {
                        if (isUserLoggedIn()) updateUiState { copy(isChildSelectorExpanded = false) }
                        else emitSideEffect(Effect.NavigateToGuestHome)
                    }

                    is Result.Error -> {
                        showError(result.error)
                        refreshFavorites()
                        refreshListening()
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                showError(Error.Unknown)
            } finally {
                updateUiState {
                    if (isUserLoggedIn()) copy(accountActionInProgress = false) else State(isGuest = true)
                }
            }
        }
    }

    private fun confirm() {
        val confirmation = uiState.value.confirmation ?: return
        updateUiState { copy(confirmation = null) }
        when (confirmation) {
            is Confirmation.Download -> runDownloadCommand(
                confirmation.id,
                downloads::removeDownload
            )

            is Confirmation.Favorite -> removeFavorite(confirmation.id)
            is Confirmation.SwitchChild -> changeAccount {
                val result = loginChild(confirmation.child.ssoId, deviceId = "")
                sendEvent(
                    AppAnalyticsEvents.ProfileSwitch(
                        sourceScreen = AppAnalyticsEvents.SourceScreens.PROFILE,
                        isSuccess = result is Result.Success,
                        errorMessage = (result as? Result.Error)?.error?.message.orEmpty(),
                    ),
                )
                result
            }

            Confirmation.Logout -> changeAccount {
                when (val result = logout()) {
                    is Result.Error -> result
                    is Result.Success -> {
                        if (isUserLoggedIn()) Result.Error(Error.NotLoggedIn)
                        else downloads.clearDownloads()
                    }
                }
            }
        }
    }

    private fun removeFavorite(id: Long) {
        val state = uiState.value
        if (deleteFavoriteJob?.isActive == true || state.accountActionInProgress) return
        val owner = state.user?.ssoId ?: return
        val previousStories = state.favoriteStories ?: return
        if (previousStories.none { it.id == id }) return

        favoritesJob?.cancel()
        updateUiState { copy(favoriteStories = previousStories.filterNot { it.id == id }) }
        deleteFavoriteJob = viewModelScope.launch {
            val result = setFavorite(id, false)
            ensureActive()
            if (result is Result.Error && uiState.value.user?.ssoId == owner) {
                updateUiState { copy(favoriteStories = previousStories) }
                showError(result.error)
            }
        }
    }

    private fun runDownloadCommand(id: String, command: suspend (String) -> Result<Unit>) {
        viewModelScope.launch {
            val result = command(id)
            if (result is Result.Error && uiState.value.downloadedStories?.any { it.id == id } == true) {
                showError(result.error)
            }
        }
    }

    private fun showError(error: Error) = emitSideEffect(Effect.ShowError(error.toUiText()))
}
