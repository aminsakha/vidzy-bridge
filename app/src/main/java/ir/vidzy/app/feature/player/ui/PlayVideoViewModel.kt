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
import ir.vidzy.domain.usecase.video.CreatePlayEventUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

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

    private var playerType = PlayerType.Online
    private var currentVideo: VideoUiModel? = null
    private var currentStream: Stream? = null
    private var currentEntityId: Long? = null
    private var registerJob: Job? = null
    private var sourceSequence = 0L
    private val reportedWatchTimeSourceKeys = mutableSetOf<Long>()
    private val watchTimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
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
            Action.SubtitlesClicked -> showTrackDialog(DialogState.Subtitles)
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
            is Action.TracksChanged -> updateTracks(action.qualities, action.subtitles)
            is Action.TrackSelected -> selectTrack(action)
            is Action.WatchTimeMeasured -> saveWatchTime(action)
        }
    }

    private fun initializeOnline(video: VideoUiModel) {
        playerType = PlayerType.Online
        setCurrentVideo(video)
        registerVideo(video.entityId)
    }

    private fun initializeOffline(video: VideoUiModel) {
        registerJob?.cancel()
        playerType = PlayerType.Offline
        setCurrentVideo(video)
        val videoHash = video.videoHash
        if (videoHash.isNullOrBlank()) {
            showSourceError(UiText.StringResource(R.string.video_play_source_error_not_found))
            return
        }

        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource =
                    PlaybackSource.Offline(
                        key = nextSourceKey(),
                        entityId = video.entityId,
                        videoHash = videoHash,
                    ),
                isAd = false,
                advertisement = null,
                isUsingIranianIp = null,
                showRetry = false,
            )
        }
    }

    private fun initializeChallenge(videoId: Long) {
        playerType = PlayerType.Online
        currentVideo = null
        currentEntityId = videoId
        resetProgressEvents()
        registerVideo(videoId)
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

    private fun setCurrentVideo(video: VideoUiModel) {
        currentVideo = video
        currentEntityId = video.entityId
        resetProgressEvents()
        updateUiState {
            copy(
                videoTitle = video.title,
                posterHash = video.image,
                qualityOptions = emptyList(),
                subtitleOptions = emptyList(),
            )
        }
    }

    private fun registerVideo(
        entityId: Long,
        skipAdvertisement: Boolean = false,
        resumePositionMs: Long = 0,
    ) {
        registerJob?.cancel()
        currentEntityId = entityId
        updateUiState { copy(pageState = PageState.Loading, showRetry = false) }

        registerJob =
            viewModelScope.launch {
                when (val result = registerVideoForStreamUseCase(entityId, BuildConfig.FLAVOR)) {
                    is Result.Success -> {
                        currentStream = result.data
                        val advertisement = result.data.advertisement
                        val shouldPlayAdvertisement =
                            !skipAdvertisement && !advertisement?.link.isNullOrBlank()

                        if (shouldPlayAdvertisement) {
                            setOnlineSource(
                                stream = result.data,
                                url = advertisement.link.orEmpty(),
                                entityId = entityId,
                                resumePositionMs = 0,
                                isAd = true,
                            )
                        } else {
                            setOnlineSource(
                                stream = result.data,
                                url = result.data.link.orEmpty(),
                                entityId = entityId,
                                resumePositionMs = resumePositionMs,
                                isAd = false,
                            )
                        }

                        checkIranianIp()
                        if (!skipAdvertisement) sendVideoStartPlayEvent(entityId)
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

        val ad = stream.advertisement
        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource =
                    PlaybackSource.Online(
                        key = nextSourceKey(),
                        entityId = entityId,
                        resumePositionMs = resumePositionMs,
                        url = url,
                        bearerToken = stream.userToken,
                        countsWatchTime = !isAd,
                    ),
                isAd = isAd,
                advertisement =
                    if (isAd && (ad != null)) {
                        PlayVideoContract.Advertisement(
                            title = ad.tittle,
                            actionLink = ad.actionLink,
                            actionImageHash = ad.imageHash,
                            skipImageHash = currentVideo?.image,
                            isSkippable = ad.isSkippable,
                            remainingSkipSeconds = ad.skipAfterInSeconds.coerceAtLeast(0),
                        )
                    } else {
                        null
                    },
                controlsVisible = true,
                controllerInteractionKey = controllerInteractionKey + 1,
                showRetry = false,
                dialogState = null,
                qualityOptions = emptyList(),
                subtitleOptions = emptyList(),
            )
        }
    }

    private fun handleRegisterError(error: Error) {
        updateUiState { copy(pageState = PageState.Error, showRetry = true) }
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
            registerVideo(entityId)
        } else {
            currentVideo?.let(::initializeOffline)
        }
    }

    private fun playNext() {
        if (uiState.value.isAd) {
            playMainVideoAfterAd()
            return
        }
        if (playerType != PlayerType.Online) return
        val video = currentVideo ?: return

        updateUiState { copy(pageState = PageState.Loading, showRetry = false) }
        viewModelScope.launch {
            when (val result = getNextVideoUseCase(video.entityId)) {
                is Result.Success -> initializeOnline(result.data.toPresentation())
                is Result.Error -> {
                    updateUiState { copy(pageState = PageState.Ready) }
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
                DialogState.Subtitles -> uiState.value.subtitleOptions.size > 1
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
        currentEntityId?.let(::registerVideo)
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
                registerVideo(
                    entityId = entityId,
                    skipAdvertisement = true,
                    resumePositionMs = action.positionMs,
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

    private fun updatePlaybackProgress(action: Action.PlaybackProgressChanged) {
        if (uiState.value.isAd) {
            val advertisement = uiState.value.advertisement ?: return
            if (!advertisement.isSkippable) return
            val skipAfterMs = advertisement.remainingSkipSeconds
            val configuredSkipSeconds = currentStream?.advertisement?.skipAfterInSeconds ?: return
            val remainingMs =
                ((configuredSkipSeconds.coerceAtLeast(0) * 1000L) - action.positionMs)
                    .coerceAtLeast(0L)
            val remaining = ((remainingMs + 999L) / 1000L).toInt()
            if (skipAfterMs != remaining) {
                updateUiState {
                    copy(advertisement = advertisement.copy(remainingSkipSeconds = remaining))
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

    private fun updateTracks(
        qualities: List<TrackOption>,
        subtitles: List<TrackOption>,
    ) {
        updateUiState { copy(qualityOptions = qualities, subtitleOptions = subtitles) }
    }

    private fun selectTrack(action: Action.TrackSelected) {
        val selectedOptions =
            when (action.type) {
                PlayVideoContract.TrackType.Video ->
                    uiState.value.qualityOptions.map { it.copy(isSelected = it.id == action.option.id) }
                PlayVideoContract.TrackType.Text ->
                    uiState.value.subtitleOptions.map {
                        it.copy(isSelected = it.id == action.option.id)
                    }
            }

        updateUiState {
            when (action.type) {
                PlayVideoContract.TrackType.Video ->
                    copy(qualityOptions = selectedOptions, dialogState = null)
                PlayVideoContract.TrackType.Text ->
                    copy(subtitleOptions = selectedOptions, dialogState = null)
            }
        }
        emitSideEffect(
            Effect.ApplyTrackSelection(
                type = action.type,
                groupId = action.option.groupId,
                trackIndex = action.option.trackIndex,
            ),
        )
    }

    private fun saveWatchTime(action: Action.WatchTimeMeasured) {
        if (action.totalPlayTimeMs <= 0) return
        if (!reportedWatchTimeSourceKeys.add(action.sourceKey)) return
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
        updateUiState { copy(pageState = PageState.Error, showRetry = true) }
        emitSideEffect(Effect.ShowMessage(message))
    }

    private fun sendVideoStartPlayEvent(entityId: Long) {
        val postId = currentVideo?.postId ?: 0
        viewModelScope.launch { createPlayEventUseCase(entityId = entityId, postId = postId) }
    }

    private fun sendVideoPlayEvent(progress: AppAnalyticsEvents.PlayVideoProgress) {
        val video = currentVideo ?: return
        sendEventUseCase(
            AppAnalyticsEvents.VideoPlay(
                contentTitle = video.title,
                contentType = video.type.name.lowercase(),
                videoProgress = progress,
            )
        )
    }

    private fun sendVideoCompleteEvent() {
        val video = currentVideo ?: return
        sendEventUseCase(
            AppAnalyticsEvents.VideoComplete(
                contentTitle = video.title,
                contentType = video.type.name.lowercase(),
            )
        )
    }

    private fun sendVideoPlayFailEvent(errorMessage: String) {
        sendEventUseCase(AppAnalyticsEvents.VideoPlayError(error = errorMessage))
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
