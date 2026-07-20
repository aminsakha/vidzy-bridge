package ir.vidzy.app.feature.player.ui

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.ui.PlayVideoContract.Action
import ir.vidzy.app.feature.player.ui.PlayVideoContract.DialogState
import ir.vidzy.app.feature.player.ui.PlayVideoContract.Effect
import ir.vidzy.app.feature.player.ui.PlayVideoContract.PageState
import ir.vidzy.app.feature.player.ui.PlayVideoContract.PlaybackErrorKind
import ir.vidzy.app.feature.player.ui.PlayVideoContract.PlaybackSource
import ir.vidzy.app.feature.player.ui.PlayVideoContract.State
import ir.vidzy.app.feature.player.ui.PlayVideoContract.TrackOption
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
        val source: PlaybackSource,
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
    private var emitted25 = false
    private var emitted50 = false
    private var emitted75 = false
    private var emitted80 = false
    private var retryAfterSubscription = false

    override fun onAction(action: Action) {
        when (action) {
            is Action.InitializeOnline -> initializeOnline(action.video)
            is Action.InitializeOffline -> initializeOffline(action.video)
            is Action.InitializeVideoId -> loadVideo(action.videoId)
            is Action.InitializeChallenge -> initializeChallenge(action.videoId)
            Action.BackClicked -> emitSideEffect(Effect.NavigateBack)
            Action.ExitAppClicked -> emitSideEffect(Effect.ExitApp)
            Action.RetryClicked -> retryPlayback()
            Action.NextClicked -> playNext()
            Action.SkipAdClicked -> playMainVideoAfterAd()
            Action.AdActionClicked -> openAdvertisementAction()
            Action.QualityClicked -> showTrackDialog(DialogState.Quality)
            Action.PremiumBuyClicked -> navigateToSubscription()
            Action.DialogDismissed -> dismissDialog()
            Action.UserInteraction -> showControls()
            Action.HideControls -> hideControls()
            Action.ScreenResumed -> retryAfterSubscriptionIfNeeded()
            Action.PlaybackBuffering -> updateUiState { copy(pageState = PageState.Loading) }
            Action.PlaybackReady ->
                updateUiState { copy(pageState = PageState.Ready, showRetry = false) }
            Action.PlaybackEnded -> onPlaybackEnded()
            is Action.PlaybackError -> onPlaybackError(action)
            is Action.PlaybackProgressChanged -> updatePlaybackProgress(action)
            is Action.PlaylistItemChanged -> onPlaylistItemChanged(action)
            is Action.TracksChanged -> updateTracks(action.qualities)
            is Action.TrackSelected -> selectTrack(action.option)
            is Action.WatchTimeMeasured -> saveWatchTime(action)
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
                playlistRevision = playlistRevision + 1,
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
        resetProgressEvents()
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
                playlistRevision = playlistRevision + 1,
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
        resetProgressEvents()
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

                        setOnlineSource(
                            stream = result.data,
                            url =
                                if (shouldPlayAdvertisement) {
                                    advertisement.link.orEmpty()
                                } else {
                                    result.data.link.orEmpty()
                                },
                            entityId = entityId,
                            resumePositionMs = if (shouldPlayAdvertisement) 0 else resumePositionMs,
                            isAd = shouldPlayAdvertisement,
                        )

                        checkIranianIp()
                    }

                    is Result.Error -> handleRegisterError(result.error)
                }
            }
    }

    private fun setOnlineSource(
        stream: Stream,
        url: String,
        entityId: Long,
        resumePositionMs: Long,
        isAd: Boolean,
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
                countsWatchTime = !isAd,
            )

        if (isAd) {
            showAdvertisement(source = source, stream = stream)
        } else {
            commitPlaylistSource(source)
        }
    }

    private fun showAdvertisement(source: PlaybackSource.Online, stream: Stream) {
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
                        playlistEntries[currentIndex] = PlaylistEntry(video = video, source = source)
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
                playlistRevision = playlistRevision + 1,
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
            when (val result = isUsingIranianIpUseCase()) {
                is Result.Success -> updateUiState { copy(isUsingIranianIp = result.data) }
                is Result.Error -> Unit
            }
        }
    }

    private fun retryPlayback() {
        val entityId = currentEntityId ?: return
        if (playerType == PlayerType.Online) {
            if (!uiState.value.isAd) pendingVideo = currentVideo
            registerVideo(
                entityId = entityId,
                target =
                    if (uiState.value.isAd) {
                        pendingRegistrationTarget
                    } else {
                        registrationTargetForCurrentItem()
                    },
            )
        } else {
            currentVideo?.let(::initializeOffline)
        }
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
        setOnlineSource(
            stream = stream,
            url = stream.link.orEmpty(),
            entityId = entityId,
            resumePositionMs = 0,
            isAd = false,
        )
    }

    private fun openAdvertisementAction() {
        uiState.value.advertisement
            ?.actionLink
            ?.takeIf { it.isNotBlank() }
            ?.let { emitSideEffect(Effect.OpenAdLink(it)) }
    }

    private fun showTrackDialog(dialogState: DialogState) {
        val hasOptions =
            when (dialogState) {
                DialogState.Quality -> uiState.value.qualityOptions.size > 1
                DialogState.Premium -> true
            }
        if (hasOptions) updateUiState { copy(dialogState = dialogState) }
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
        if (uiState.value.dialogState == DialogState.Premium) {
            updateUiState { copy(dialogState = null) }
            emitSideEffect(Effect.NavigateBack)
        } else {
            updateUiState { copy(dialogState = null) }
        }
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
                if (!uiState.value.isAd) pendingVideo = currentVideo
                registerVideo(
                    entityId = entityId,
                    skipAdvertisement = true,
                    resumePositionMs = action.positionMs,
                    target =
                        if (uiState.value.isAd) {
                            pendingRegistrationTarget
                        } else {
                            registrationTargetForCurrentItem()
                        },
                )
            }

            PlaybackErrorKind.Network -> {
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
        if (index == -1) return
        val entry = playlistEntries[index]
        playerType = if (entry.source is PlaybackSource.Online) PlayerType.Online else PlayerType.Offline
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

    private fun updatePlaybackProgress(action: Action.PlaybackProgressChanged) {
        if (uiState.value.isAd) {
            val advertisement = uiState.value.advertisement ?: return
            if (!advertisement.isSkippable) return
            val previousRemainingSeconds = advertisement.remainingSkipSeconds
            val configuredSkipSeconds = currentStream?.advertisement?.skipAfterInSeconds ?: return
            val remainingMs =
                ((configuredSkipSeconds.coerceAtLeast(0) * 1000L) - action.positionMs)
                    .coerceAtLeast(0L)
            val remainingSeconds = ((remainingMs + 999L) / 1000L).toInt()
            if (previousRemainingSeconds != remainingSeconds) {
                updateUiState {
                    copy(
                        advertisement =
                            advertisement.copy(remainingSkipSeconds = remainingSeconds),
                    )
                }
            }
            return
        }

        if (action.durationMs <= 0) return
        val percent = (action.positionMs * 100f) / action.durationMs
        if (percent >= 25 && !emitted25) {
            emitted25 = true
            sendVideoPlayEvent(AppAnalyticsEvents.PlayVideoProgress.VIDEO_25_PERCENT)
        }
        if (percent >= 50 && !emitted50) {
            emitted50 = true
            sendVideoPlayEvent(AppAnalyticsEvents.PlayVideoProgress.VIDEO_50_PERCENT)
        }
        if (percent >= 75 && !emitted75) {
            emitted75 = true
            sendVideoPlayEvent(AppAnalyticsEvents.PlayVideoProgress.VIDEO_75_PERCENT)
        }
        if (percent >= 80 && !emitted80) {
            emitted80 = true
            sendVideoCompleteEvent()
        }
    }

    private fun updateTracks(qualities: List<TrackOption>) {
        updateUiState { copy(qualityOptions = qualities) }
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
        if (action.totalPlayTimeMs <= 0) return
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

    private fun sendVideoPlayEvent(progress: AppAnalyticsEvents.PlayVideoProgress) {
        val video = currentVideo ?: return
        sendEventUseCase(
            AppAnalyticsEvents.VideoPlay(
                contentTitle = video.title,
                contentType = video.type.name.lowercase(),
                videoProgress = progress,
            ),
        )
    }

    private fun sendVideoCompleteEvent() {
        val video = currentVideo ?: return
        sendEventUseCase(
            AppAnalyticsEvents.VideoComplete(
                contentTitle = video.title,
                contentType = video.type.name.lowercase(),
            ),
        )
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

    private fun resetProgressEvents() {
        emitted25 = false
        emitted50 = false
        emitted75 = false
        emitted80 = false
    }

    private fun nextSourceKey(): Long = ++sourceSequence

    override fun onCleared() {
        registerJob?.cancel()
        super.onCleared()
    }
}
