package ir.vidzy.app.feature.player

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.PlayVideoContract.Action
import ir.vidzy.app.feature.player.PlayVideoContract.DialogState
import ir.vidzy.app.feature.player.PlayVideoContract.Effect
import ir.vidzy.app.feature.player.PlayVideoContract.PageState
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackErrorKind
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackSource
import ir.vidzy.app.feature.player.PlayVideoContract.State
import ir.vidzy.app.feature.player.PlayVideoContract.TrackOption
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.*
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class PlayVideoViewModel
@Inject
constructor(
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val createPlayEventUseCase: CreatePlayEventUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<State, Action, Effect>(State()) {

    private enum class PlayerType {
        Online,
        Offline,
    }

    private enum class RegistrationTarget {
        ResetPlaylist,
        AppendPlaylist,
        ReplaceCurrent,
    }

    private data class PlaylistEntry(
        val video: VideoUiModel?,
        val source: PlaybackSource.Content,
    )

    private var playerType = PlayerType.Online
    private var currentVideo: VideoUiModel? = null
    private var pendingVideo: VideoUiModel? = null
    private var currentStream: Stream? = null
    private var currentEntityId: Long? = null
    private var pendingRegistrationTarget = RegistrationTarget.ResetPlaylist
    private var registerJob: Job? = null
    private var sourceSequence = 0L
    private val playlistEntries = mutableListOf<PlaylistEntry>()
    private val watchTimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var hasMoreContent = true
    private var retryAfterSubscription = false
    private var pendingRetryPositionMs = 0L

    override fun onAction(action: Action) {
        when (action) {
            is Action.InitializeOnline -> initializeOnline(action.video)
            is Action.InitializeOffline -> initializeOffline(action.video)
            is Action.InitializeVideoId -> loadVideo(action.videoId)
            is Action.InitializeChallenge -> initializeChallenge(action.videoId)
            Action.BackClicked -> emitSideEffect(Effect.NavigateBack)
            Action.RetryClicked -> retryPlayback()
            Action.NextClicked -> playNext()
            Action.SkipAdClicked -> playMainVideoAfterAd()
            Action.AdActionClicked -> openAdvertisementAction()
            Action.QualityClicked -> showQualityDialog()
            Action.PremiumBuyClicked -> navigateToSubscription()
            Action.DialogDismissed -> dismissDialog()
            Action.UserInteraction -> showControls()
            Action.HideControls -> hideControls()
            Action.ScreenResumed -> retryAfterSubscriptionIfNeeded()
            Action.PlaybackBuffering -> updateUiState { copy(pageState = PageState.Loading) }
            Action.PlaybackReady -> {
                pendingRetryPositionMs = 0L
                updateUiState { copy(pageState = PageState.Ready, showRetry = false) }
            }

            Action.PlaybackEnded -> onPlaybackEnded()
            is Action.PlaybackError -> onPlaybackError(action)
            is Action.AdvertisementProgressChanged -> updateAdvertisementProgress(action)
            is Action.PlaylistItemChanged -> onPlaylistItemChanged(action)
            is Action.TracksChanged -> updateUiState { copy(qualityOptions = action.qualities) }
            is Action.TrackSelected -> selectTrack(action.option)
            is Action.WatchTimeMeasured -> if (!uiState.value.isAd) saveWatchTime(action)
        }
    }

    private fun initializeOnline(video: VideoUiModel) {
        registerJob?.cancel()
        playerType = PlayerType.Online
        playlistEntries.clear()
        hasMoreContent = true
        pendingVideo = video
        setCurrentVideo(video)
        clearPlaylistState()
        registerVideo(video.entityId, target = RegistrationTarget.ResetPlaylist)
    }

    private fun initializeOffline(video: VideoUiModel) {
        registerJob?.cancel()
        playerType = PlayerType.Offline
        playlistEntries.clear()
        hasMoreContent = false
        pendingVideo = video
        setCurrentVideo(video)
        val videoHash = video.videoHash
        if (videoHash.isNullOrBlank()) {
            showSourceError(UiText.StringResource(R.string.video_play_source_error_not_found))
            return
        }

        val source =
            PlaybackSource.Offline(
                key = nextSourceKey(),
                entityId = video.entityId,
                videoHash = videoHash,
            )
        playlistEntries += PlaylistEntry(video = video, source = source)
        pendingRegistrationTarget = RegistrationTarget.ReplaceCurrent
        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource = source,
                playlistSources = listOf(source),
                currentPlaylistIndex = 0,
                isAd = false,
                advertisement = null,
                isUsingIranianIp = null,
                showRetry = false,
                canRequestNext = false,
                isRequestingNext = false,
            )
        }
    }

    private fun initializeChallenge(videoId: Long) {
        registerJob?.cancel()
        playerType = PlayerType.Online
        playlistEntries.clear()
        hasMoreContent = false
        currentVideo = null
        pendingVideo = null
        currentEntityId = videoId
        clearPlaylistState()
        registerVideo(videoId, target = RegistrationTarget.ResetPlaylist)
    }

    private fun loadVideo(videoId: Long) {
        playerType = PlayerType.Online
        updateUiState { copy(pageState = PageState.Loading, showRetry = false) }
        viewModelScope.launch {
            when (val result = getVideoUseCase(videoId)) {
                is Result.Success -> initializeOnline(result.data.toPresentation())
                is Result.Error -> {
                    sendVideoPlayFailEvent(result.error.message.orEmpty())
                    showSourceError(result.error.toUiText())
                }
            }
        }
    }

    private fun clearPlaylistState() {
        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource = null,
                playlistSources = emptyList(),
                currentPlaylistIndex = -1,
                isAd = false,
                advertisement = null,
                qualityOptions = emptyList(),
                canRequestNext = false,
                isRequestingNext = false,
                showRetry = false,
            )
        }
    }

    private fun setCurrentVideo(video: VideoUiModel?) {
        currentVideo = video
        currentEntityId = video?.entityId ?: currentEntityId
        updateUiState {
            copy(
                videoTitle = video?.title.orEmpty(),
                posterHash = video?.image,
                qualityOptions = emptyList(),
            )
        }
    }

    private fun registerVideo(
        entityId: Long,
        skipAdvertisement: Boolean = false,
        resumePositionMs: Long = 0,
        target: RegistrationTarget = registrationTargetForCurrentItem(),
    ) {
        registerJob?.cancel()
        currentEntityId = entityId
        pendingRegistrationTarget = target
        updateUiState {
            copy(
                pageState = PageState.Loading,
                showRetry = false,
                canRequestNext = false,
            )
        }

        registerJob =
            viewModelScope.launch {
                when (val result = registerVideoForStreamUseCase(entityId, BuildConfig.FLAVOR)) {
                    is Result.Success -> {
                        currentStream = result.data
                        val advertisement = result.data.advertisement
                        val shouldPlayAdvertisement =
                            !skipAdvertisement && !advertisement?.link.isNullOrBlank()

                        if (shouldPlayAdvertisement) {
                            setAdvertisementSource(
                                stream = result.data,
                                url = advertisement.link.orEmpty(),
                                entityId = entityId,
                            )
                        } else {
                            setOnlineContentSource(
                                stream = result.data,
                                url = result.data.link.orEmpty(),
                                entityId = entityId,
                                resumePositionMs = resumePositionMs,
                            )
                        }

                        checkIranianIp()
                    }

                    is Result.Error -> handleRegisterError(result.error)
                }
            }
    }

    private fun setOnlineContentSource(
        stream: Stream,
        url: String,
        entityId: Long,
        resumePositionMs: Long,
    ) {
        if (url.isBlank()) {
            showSourceError(UiText.StringResource(R.string.video_play_source_error_not_found))
            return
        }

        val source =
            PlaybackSource.Online(
                key = nextSourceKey(),
                entityId = entityId,
                resumePositionMs = resumePositionMs,
                url = url,
                bearerToken = stream.userToken,
            )

        commitPlaylistSource(source)
    }

    private fun setAdvertisementSource(stream: Stream, url: String, entityId: Long) {
        if (url.isBlank()) {
            showSourceError(UiText.StringResource(R.string.video_play_source_error_not_found))
            return
        }

        showAdvertisement(
            source =
                PlaybackSource.Ad(
                    key = nextSourceKey(),
                    entityId = entityId,
                    url = url,
                    bearerToken = stream.userToken,
                ),
            stream = stream,
        )
    }

    private fun showAdvertisement(source: PlaybackSource.Ad, stream: Stream) {
        val ad = stream.advertisement
        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource = source,
                isAd = true,
                advertisement =
                    ad?.let {
                        PlayVideoContract.Advertisement(
                            title = it.tittle,
                            actionLink = it.actionLink,
                            actionImageHash = it.imageHash,
                            skipImageHash = (pendingVideo ?: currentVideo)?.image,
                            isSkippable = it.isSkippable,
                            remainingSkipSeconds = it.skipAfterInSeconds.coerceAtLeast(0),
                        )
                    },
                controlsVisible = false,
                controllerInteractionKey = controllerInteractionKey + 1,
                showRetry = false,
                dialogState = null,
                qualityOptions = emptyList(),
                canRequestNext = false,
            )
        }
    }

    private fun commitPlaylistSource(source: PlaybackSource.Online) {
        val currentIndex = uiState.value.currentPlaylistIndex
        val existingEntry = playlistEntries.getOrNull(currentIndex)
        val video = pendingVideo ?: existingEntry?.video ?: currentVideo
        val targetIndex =
            when (pendingRegistrationTarget) {
                RegistrationTarget.ResetPlaylist -> {
                    playlistEntries.clear()
                    playlistEntries += PlaylistEntry(video = video, source = source)
                    0
                }

                RegistrationTarget.AppendPlaylist -> {
                    while (playlistEntries.lastIndex > currentIndex) {
                        playlistEntries.removeAt(playlistEntries.lastIndex)
                    }
                    playlistEntries += PlaylistEntry(video = video, source = source)
                    playlistEntries.lastIndex
                }

                RegistrationTarget.ReplaceCurrent -> {
                    if (currentIndex in playlistEntries.indices) {
                        playlistEntries[currentIndex] =
                            PlaylistEntry(video = video, source = source)
                        currentIndex
                    } else {
                        playlistEntries.clear()
                        playlistEntries += PlaylistEntry(video = video, source = source)
                        0
                    }
                }
            }

        val completedTarget = pendingRegistrationTarget
        playerType = PlayerType.Online
        setCurrentVideo(video)
        pendingVideo = video
        pendingRegistrationTarget = RegistrationTarget.ReplaceCurrent
        if (completedTarget != RegistrationTarget.ReplaceCurrent) {
            sendVideoStartPlayEvent(entityId = source.entityId, video = video)
        }

        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource = source,
                playlistSources = playlistEntries.map(PlaylistEntry::source),
                currentPlaylistIndex = targetIndex,
                isAd = false,
                advertisement = null,
                controlsVisible = false,
                controllerInteractionKey = controllerInteractionKey + 1,
                showRetry = false,
                dialogState = null,
                qualityOptions = emptyList(),
                canRequestNext = video != null && hasMoreContent,
                isRequestingNext = false,
            )
        }
    }

    private fun handleRegisterError(error: Error) {
        updateUiState {
            copy(
                pageState = PageState.Error,
                showRetry = true,
                isRequestingNext = false,
                canRequestNext = false,
            )
        }
        when (error) {
            Error.NotFound -> {
                sendVideoPlayFailEvent("Story Not Found")
                emitSideEffect(
                    Effect.ShowMessage(
                        UiText.StringResource(R.string.video_play_source_error_not_found),
                    ),
                )
            }

            Error.AccessDenied,
            Error.FinishedMovieFreemium,
            Error.FinishedEpisodeFreemium,
                -> {
                getSubscriptionTimeEndsUseCase()
                updateUiState {
                    copy(
                        pageState = PageState.Ready,
                        playbackSource = null,
                        showRetry = false,
                        dialogState = DialogState.Premium,
                    )
                }
            }

            Error.NotLoggedIn,
            Error.TokenExpired,
                -> Unit

            else -> {
                sendVideoPlayFailEvent(error.message.orEmpty())
                emitSideEffect(Effect.ShowMessage(error.toUiText()))
            }
        }
    }

    private fun checkIranianIp() {
        if (playerType != PlayerType.Online) return
        viewModelScope.launch {
            val result = isUsingIranianIpUseCase()
            if (result is Result.Success) {
                updateUiState { copy(isUsingIranianIp = result.data) }
            }
        }
    }

    private fun retryPlayback() {
        val entityId = currentEntityId ?: return
        if (playerType == PlayerType.Online) {
            val isAd = uiState.value.isAd
            retryOnlinePlayback(
                entityId = entityId,
                skipAdvertisement = !isAd,
                resumePositionMs = if (isAd) 0L else pendingRetryPositionMs,
            )
        } else {
            currentVideo?.let(::initializeOffline)
        }
    }

    private fun retryOnlinePlayback(
        entityId: Long,
        skipAdvertisement: Boolean = false,
        resumePositionMs: Long = 0,
    ) {
        val isAd = uiState.value.isAd
        if (!isAd) pendingVideo = currentVideo
        registerVideo(
            entityId = entityId,
            skipAdvertisement = skipAdvertisement,
            resumePositionMs = resumePositionMs,
            target =
                if (isAd) {
                    pendingRegistrationTarget
                } else {
                    registrationTargetForCurrentItem()
                },
        )
    }

    private fun playNext() {
        if (uiState.value.isAd) {
            playMainVideoAfterAd()
            return
        }
        if (playerType != PlayerType.Online || !hasMoreContent) return
        if (uiState.value.isRequestingNext) return
        val video = currentVideo ?: return

        updateUiState {
            copy(
                pageState = PageState.Loading,
                showRetry = false,
                canRequestNext = false,
                isRequestingNext = true,
            )
        }
        viewModelScope.launch {
            when (val result = getNextVideoUseCase(video.entityId)) {
                is Result.Success -> {
                    pendingVideo = result.data.toPresentation()
                    registerVideo(
                        entityId = result.data.entityId,
                        target = RegistrationTarget.AppendPlaylist,
                    )
                }

                is Result.Error -> {
                    if (result.error == Error.NotFound) hasMoreContent = false
                    updateUiState {
                        copy(
                            pageState = PageState.Ready,
                            canRequestNext = hasMoreContent,
                            isRequestingNext = false,
                        )
                    }
                    emitSideEffect(Effect.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }

    private fun playMainVideoAfterAd() {
        val stream = currentStream ?: return
        val entityId = currentEntityId ?: return
        setOnlineContentSource(
            stream = stream,
            url = stream.link.orEmpty(),
            entityId = entityId,
            resumePositionMs = 0,
        )
    }

    private fun openAdvertisementAction() {
        uiState.value.advertisement
            ?.actionLink
            ?.takeIf { it.isNotBlank() }
            ?.let { emitSideEffect(Effect.OpenAdLink(it)) }
    }

    private fun showQualityDialog() {
        if (uiState.value.qualityOptions.size > 1) {
            updateUiState { copy(dialogState = DialogState.Quality) }
        }
    }

    private fun navigateToSubscription() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.PLAY_VIDEO))
        retryAfterSubscription = true
        updateUiState { copy(dialogState = null) }
        emitSideEffect(Effect.NavigateToSubscription)
    }

    private fun retryAfterSubscriptionIfNeeded() {
        if (!retryAfterSubscription) return
        retryAfterSubscription = false
        currentEntityId?.let { entityId ->
            registerVideo(entityId = entityId, target = pendingRegistrationTarget)
        }
    }

    private fun dismissDialog() {
        val navigateBack = uiState.value.dialogState == DialogState.Premium
        updateUiState { copy(dialogState = null) }
        if (navigateBack) emitSideEffect(Effect.NavigateBack)
    }

    private fun showControls() {
        updateUiState {
            copy(
                controlsVisible = true,
                controllerInteractionKey = controllerInteractionKey + 1,
            )
        }
    }

    private fun hideControls() {
        if (!uiState.value.isAd) updateUiState { copy(controlsVisible = false) }
    }

    private fun onPlaybackEnded() {
        updateUiState { copy(pageState = PageState.Ready) }
        if (uiState.value.isAd) playMainVideoAfterAd() else playNext()
    }

    private fun onPlaybackError(action: Action.PlaybackError) {
        when (action.kind) {
            PlaybackErrorKind.BadHttpStatus -> {
                val entityId = currentEntityId ?: return
                val isAd = uiState.value.isAd
                retryOnlinePlayback(
                    entityId = entityId,
                    skipAdvertisement = !isAd,
                    resumePositionMs = if (isAd) 0L else action.positionMs,
                )
            }

            PlaybackErrorKind.Network -> {
                if (!uiState.value.isAd) pendingRetryPositionMs = action.positionMs
                updateUiState { copy(pageState = PageState.Error, showRetry = true) }
                emitSideEffect(
                    Effect.ShowMessage(UiText.StringResource(R.string.error_no_network)),
                )
            }

            PlaybackErrorKind.Other -> {
                sendVideoPlayFailEvent(action.message.orEmpty())
                showSourceError(UiText.StringResource(R.string.video_play_source_error))
            }
        }
    }

    private fun onPlaylistItemChanged(action: Action.PlaylistItemChanged) {
        val index = playlistEntries.indexOfFirst { it.source.key == action.sourceKey }
        val entry = playlistEntries.getOrNull(index) ?: return
        playerType =
            if (entry.source is PlaybackSource.Online) PlayerType.Online else PlayerType.Offline
        setCurrentVideo(entry.video)
        currentEntityId = entry.source.entityId
        pendingVideo = entry.video
        pendingRegistrationTarget = RegistrationTarget.ReplaceCurrent
        if (action.shouldCreatePlayEvent) {
            sendVideoStartPlayEvent(entityId = entry.source.entityId, video = entry.video)
        }
        updateUiState {
            copy(
                playbackSource = entry.source,
                currentPlaylistIndex = index,
                isAd = false,
                advertisement = null,
                qualityOptions = emptyList(),
                canRequestNext = entry.video != null && hasMoreContent,
                isRequestingNext = false,
            )
        }
    }

    private fun updateAdvertisementProgress(action: Action.AdvertisementProgressChanged) {
        if (!uiState.value.isAd) return
        val advertisement = uiState.value.advertisement ?: return
        if (!advertisement.isSkippable) return
        val configuredSkipSeconds = currentStream?.advertisement?.skipAfterInSeconds ?: return
        val remainingMs =
            ((configuredSkipSeconds.coerceAtLeast(0) * 1000L) - action.positionMs)
                .coerceAtLeast(0L)
        val remainingSeconds = ((remainingMs + 999L) / 1000L).toInt()
        if (advertisement.remainingSkipSeconds != remainingSeconds) {
            updateUiState {
                copy(
                    advertisement =
                        advertisement.copy(remainingSkipSeconds = remainingSeconds),
                )
            }
        }
    }

    private fun selectTrack(option: TrackOption) {
        val selectedOptions =
            uiState.value.qualityOptions.map { it.copy(isSelected = it.id == option.id) }
        updateUiState { copy(qualityOptions = selectedOptions, dialogState = null) }
        emitSideEffect(
            Effect.ApplyQualitySelection(
                groupId = option.groupId,
                trackIndex = option.trackIndex,
            ),
        )
    }

    private fun saveWatchTime(action: Action.WatchTimeMeasured) {
        val seconds = action.totalPlayTimeMs / 1000
        if (seconds <= 0) return

        watchTimeScope.launch {
            saveWatchTimeUseCase(
                entityId = action.entityId,
                watchTime = seconds,
                marketType = BuildConfig.FLAVOR,
            )
        }
    }

    private fun showSourceError(message: UiText) {
        updateUiState {
            copy(
                pageState = PageState.Error,
                showRetry = true,
                isRequestingNext = false,
            )
        }
        emitSideEffect(Effect.ShowMessage(message))
    }

    private fun sendVideoStartPlayEvent(entityId: Long, video: VideoUiModel?) {
        viewModelScope.launch {
            createPlayEventUseCase(entityId = entityId, postId = video?.postId ?: 0)
        }
    }

    private fun sendVideoPlayFailEvent(errorMessage: String) {
        sendEventUseCase(AppAnalyticsEvents.VideoPlayError(error = errorMessage))
    }

    private fun registrationTargetForCurrentItem(): RegistrationTarget =
        if (playlistEntries.isEmpty()) {
            RegistrationTarget.ResetPlaylist
        } else {
            RegistrationTarget.ReplaceCurrent
        }

    private fun nextSourceKey(): Long = ++sourceSequence

    override fun onCleared() {
        registerJob?.cancel()
        super.onCleared()
    }
}
