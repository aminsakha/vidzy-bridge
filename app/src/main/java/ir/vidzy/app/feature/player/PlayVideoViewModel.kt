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
import ir.vidzy.app.feature.player.PlayVideoContract.PlaylistEntry
import ir.vidzy.app.feature.player.PlayVideoContract.State
import ir.vidzy.app.feature.player.PlayVideoContract.TrackOption
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.general.ReportClientMessageUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import javax.inject.Inject

@HiltViewModel
class PlayVideoViewModel
@Inject
constructor(
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    private val reportClientMessageUseCase: ReportClientMessageUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<State, Action, Effect>(State()) {

    private enum class RegistrationTarget {
        ResetPlaylist,
        AppendPlaylist,
        ReplaceCurrent,
    }

    private var pendingVideo: VideoUiModel? = null
    private var currentStream: Stream? = null
    private var currentEntityId: Long? = null
    private var pendingRegistrationTarget = RegistrationTarget.ResetPlaylist
    private var registerJob: Job? = null
    private var sourceSequence = 0L
    private val watchTimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val clientMessageScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var hasMoreContent = true
    private var retryAfterSubscription = false
    private var pendingRetryPositionMs = 0L
    private var automaticHttpRetryUsed = false
    private val startedPlaybackSourceKeys = mutableSetOf<Long>()
    private val reportedPlaybackMilestones = mutableMapOf<Long, MutableSet<Int>>()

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
                automaticHttpRetryUsed = false
                updateUiState { copy(pageState = PageState.Ready, showRetry = false) }
            }

            Action.PlaybackEnded -> onPlaybackEnded()
            is Action.FirstFrameRendered -> {
                val video = uiState.value.playlist.firstOrNull { it.source.key == action.sourceKey }?.video
                if (video != null && startedPlaybackSourceKeys.add(action.sourceKey)) {
                    sendEventUseCase(AppAnalyticsEvents.VideoPlay(video.title, video.type.name.lowercase()))
                }
            }
            is Action.PlaybackProgressChanged -> reportPlaybackProgress(action)
            is Action.PlaybackError -> onPlaybackError(action)
            is Action.AdvertisementProgressChanged -> updateAdvertisementProgress(action)
            is Action.PlaylistItemChanged -> onPlaylistItemChanged(action)
            is Action.TracksChanged -> updateUiState { copy(qualityOptions = action.qualities) }
            is Action.TrackSelected -> selectTrack(action.option)
            is Action.WatchTimeFinalized -> saveWatchTime(action)
            is Action.ReportClientMessage -> reportClientMessage(action)
        }
    }

    private fun initializeOnline(video: VideoUiModel) {
        hasMoreContent = true
        pendingVideo = video
        setCurrentVideo(video)
        clearPlaylistState()
        registerVideo(video.entityId, target = RegistrationTarget.ResetPlaylist)
    }

    private fun initializeOffline(video: VideoUiModel) {
        registerJob?.cancel()
        hasMoreContent = false
        pendingVideo = video
        setCurrentVideo(video)
        val source =
            PlaybackSource.Offline(
                key = nextSourceKey(),
                entityId = video.entityId,
                videoHash = video.videoHash.orEmpty(),
            )
        if (source.videoHash.isBlank()) {
            updateUiState {
                copy(
                    playbackSource = null,
                    playlist = listOf(PlaylistEntry(video = video, source = source)),
                    currentPlaylistIndex = 0,
                    isAd = false,
                    advertisement = null,
                    isUsingIranianIp = null,
                    canRequestNext = false,
                    isRequestingNext = false,
                )
            }
            showSourceError(UiText.StringResource(R.string.video_play_source_error_not_found))
            return
        }

        pendingVideo = null
        pendingRegistrationTarget = RegistrationTarget.ReplaceCurrent
        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource = source,
                playlist = listOf(PlaylistEntry(video = video, source = source)),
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
        hasMoreContent = false
        pendingVideo = null
        currentEntityId = videoId
        clearPlaylistState()
        registerVideo(videoId, target = RegistrationTarget.ResetPlaylist)
    }

    private fun loadVideo(videoId: Long) {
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
                playlist = emptyList(),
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
                            skipImageHash =
                                (pendingVideo ?: uiState.value.currentPlaylistEntry?.video)?.image,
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
        val state = uiState.value
        val currentIndex = state.currentPlaylistIndex
        val video = pendingVideo ?: state.currentPlaylistEntry?.video
        val (playlist, targetIndex) =
            when (pendingRegistrationTarget) {
                RegistrationTarget.ResetPlaylist ->
                    listOf(PlaylistEntry(video = video, source = source)) to 0

                RegistrationTarget.AppendPlaylist -> {
                    val updatedPlaylist =
                        state.playlist.take(currentIndex + 1) +
                            PlaylistEntry(video = video, source = source)
                    updatedPlaylist to updatedPlaylist.lastIndex
                }

                RegistrationTarget.ReplaceCurrent -> {
                    if (currentIndex in state.playlist.indices) {
                        val updatedPlaylist =
                            state.playlist.mapIndexed { index, entry ->
                                if (index == currentIndex) {
                                    PlaylistEntry(video = video, source = source)
                                } else {
                                    entry
                                }
                            }
                        updatedPlaylist to currentIndex
                    } else {
                        listOf(PlaylistEntry(video = video, source = source)) to 0
                    }
                }
            }

        setCurrentVideo(video)
        pendingVideo = null
        pendingRegistrationTarget = RegistrationTarget.ReplaceCurrent

        updateUiState {
            copy(
                pageState = PageState.Loading,
                playbackSource = source,
                playlist = playlist,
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
        if (currentPlaybackSource() is PlaybackSource.Offline) return
        viewModelScope.launch {
            val result = isUsingIranianIpUseCase()
            if (result is Result.Success) {
                updateUiState { copy(isUsingIranianIp = result.data) }
            }
        }
    }

    private fun retryPlayback() {
        val entityId = currentEntityId ?: return
        if (currentPlaybackSource() !is PlaybackSource.Offline) {
            val isAd = uiState.value.isAd
            retryOnlinePlayback(
                entityId = entityId,
                skipAdvertisement = !isAd,
                resumePositionMs = if (isAd) 0L else pendingRetryPositionMs,
            )
        } else {
            (pendingVideo ?: uiState.value.currentPlaylistEntry?.video)
                ?.let(::initializeOffline)
        }
    }

    private fun retryOnlinePlayback(
        entityId: Long,
        skipAdvertisement: Boolean = false,
        resumePositionMs: Long = 0,
    ) {
        val isAd = uiState.value.isAd
        if (!isAd) {
            pendingVideo = uiState.value.currentPlaylistEntry?.video ?: pendingVideo
        }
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
        if (currentPlaybackSource() !is PlaybackSource.Online || !hasMoreContent) return
        if (uiState.value.isRequestingNext) return
        val video = uiState.value.currentPlaylistEntry?.video ?: return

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
            ?.let { link ->
                sendEventUseCase(AppAnalyticsEvents.BannerClick(link, SourceScreens.PLAYER_END))
                emitSideEffect(Effect.OpenAdLink(link))
            }
    }

    private fun showQualityDialog() {
        if (uiState.value.qualityOptions.size > 1) {
            updateUiState { copy(dialogState = DialogState.Quality) }
        }
    }

    private fun navigateToSubscription() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.WATCH_TIME_GATE))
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
                val isAd = uiState.value.isAd
                val entityId = currentEntityId
                if (
                    entityId != null &&
                    isRecoverableHttpStatus(action.httpStatusCode) &&
                    !automaticHttpRetryUsed
                ) {
                    automaticHttpRetryUsed = true
                    retryOnlinePlayback(
                        entityId = entityId,
                        skipAdvertisement = !isAd,
                        resumePositionMs = if (isAd) 0L else action.positionMs,
                    )
                } else {
                    if (!isAd) pendingRetryPositionMs = action.positionMs
                    sendVideoPlayFailEvent(action.message.orEmpty())
                    showSourceError(UiText.StringResource(R.string.video_play_source_error))
                }
            }

            PlaybackErrorKind.Network -> {
                sendVideoPlayFailEvent(action.message.orEmpty())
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
        val playlist = uiState.value.playlist
        val index = playlist.indexOfFirst { it.source.key == action.sourceKey }
        val entry = playlist.getOrNull(index) ?: return
        setCurrentVideo(entry.video)
        currentEntityId = entry.source.entityId
        pendingVideo = null
        pendingRegistrationTarget = RegistrationTarget.ReplaceCurrent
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

    private fun saveWatchTime(action: Action.WatchTimeFinalized) {
        val watchDurationSeconds = action.watchDurationMs / 1000
        if (watchDurationSeconds <= 0) return

        val includePendingWatchTime = uiState.value.playlist.any {
            it.source.entityId == action.entityId && it.source is PlaybackSource.Online
        }
        watchTimeScope.launch {
            saveWatchTimeUseCase(
                entityId = action.entityId,
                watchDurationSeconds = watchDurationSeconds,
                playbackPositionSeconds = action.playbackPositionMs.coerceAtLeast(0) / 1000,
                totalDurationSeconds = action.totalDurationMs.coerceAtLeast(0) / 1000,
                marketType = BuildConfig.FLAVOR,
                accumulateOnError = true,
                includePendingWatchTime = includePendingWatchTime,
            )
        }
    }

    private fun reportClientMessage(action: Action.ReportClientMessage) {
        clientMessageScope.launch {
            reportClientMessageUseCase(action.type, action.metadata)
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

    private fun sendVideoPlayFailEvent(errorMessage: String) {
        sendEventUseCase(AppAnalyticsEvents.VideoPlayError(error = errorMessage))
    }

    private fun reportPlaybackProgress(action: Action.PlaybackProgressChanged) {
        val video = uiState.value.playlist.firstOrNull { it.source.key == action.sourceKey }?.video ?: return
        if (
            action.sourceKey !in startedPlaybackSourceKeys ||
            action.durationMs <= 0 ||
            action.positionMs < 0
        ) {
            return
        }
        val percent = action.positionMs.toDouble() / action.durationMs * 100
        val reportedMilestones =
            reportedPlaybackMilestones.getOrPut(action.sourceKey) { mutableSetOf() }
        listOf(25, 50, 75, 80)
            .filter { milestone ->
                (if (milestone == 80) percent > 80 else percent >= milestone) &&
                    reportedMilestones.add(milestone)
            }
            .forEach { progress ->
                if (progress == 80) {
                    sendEventUseCase(AppAnalyticsEvents.VideoComplete(video.title, video.type.name.lowercase()))
                } else {
                    sendEventUseCase(
                        AppAnalyticsEvents.VideoPlay(video.title, video.type.name.lowercase(), "${progress}_percent")
                    )
                }
            }
    }

    private fun registrationTargetForCurrentItem(): RegistrationTarget =
        if (uiState.value.playlist.isEmpty()) {
            RegistrationTarget.ResetPlaylist
        } else {
            RegistrationTarget.ReplaceCurrent
        }

    private fun currentPlaybackSource(): PlaybackSource? =
        uiState.value.playbackSource ?: uiState.value.currentPlaylistEntry?.source

    private fun isRecoverableHttpStatus(statusCode: Int?): Boolean =
        statusCode == HttpURLConnection.HTTP_UNAUTHORIZED ||
            statusCode == HttpURLConnection.HTTP_FORBIDDEN

    private fun nextSourceKey(): Long = ++sourceSequence

}
