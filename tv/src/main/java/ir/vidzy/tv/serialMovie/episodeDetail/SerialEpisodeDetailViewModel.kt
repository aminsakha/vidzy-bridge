package ir.vidzy.tv.serialMovie.episodeDetail

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.runtime.RuntimeConfig
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.favorite.AddToFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.IsFavUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import ir.vidzy.domain.usecase.serial.GetEpisodesOfSeasonUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.downloader.domain.usecase.DownloadsListUseCase
import ir.vidzy.downloader.domain.usecase.PauseDownloadUseCase
import ir.vidzy.downloader.domain.usecase.ResumeDownloadUseCase
import ir.vidzy.downloader.domain.usecase.StartDownloadUseCase
import ir.vidzy.tv.common.component.model.VideoItemModel
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.model.DownloadStateUiModel
import ir.vidzy.tv.common.model.FilmDetailModel
import ir.vidzy.tv.common.model.VideoModel
import ir.vidzy.tv.common.model.toDomain
import ir.vidzy.tv.common.model.toDownloadUiModel
import ir.vidzy.tv.common.model.toFilmDetailModel
import ir.vidzy.tv.common.model.toPresentation
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SerialEpisodeDetailViewModel
@Inject
constructor(
    private val getEpisodesOfSeasonUseCase: GetEpisodesOfSeasonUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val isFavUseCase: IsFavUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val downloadRequestUseCase: DownloadRequestUseCase,
    private val downloadsListUseCase: DownloadsListUseCase,
    private val startDownloadUseCase: StartDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
) : BaseViewModel<SerialEpisodeDetailViewModel.State, SerialEpisodeDetailViewModel.Event>(State()) {

    data class State(
        val videosList: ImmutableList<VideoItemModel> = persistentListOf(),
        val videosListState: UiState<List<Video>> = UiState.NotLoaded,
        val videosState: UiState<Video> = UiState.NotLoaded,
        val banner: String? = null,
        val detail: FilmDetailModel? = null,
        val seasonId: Long? = null,
        val isServerError: Boolean = false,
        val isInternetError: Boolean = false,
        val isNoData: Boolean = false,
        val favoriteState: UiState<Unit> = UiState.NotLoaded,
        val favedStateSwitched: Boolean = false,
        val video: VideoModel? = null,
        val showDownloadDialog: Boolean = false,
        val downloadRequestState: UiState<Boolean> = UiState.NotLoaded,
        val isPermitToDownload: Boolean = false,
        val showExistInPausedDownloadList: Boolean = false,
        val showExistInDownloadingList: Boolean = false,
        val isVideoDownloaded: Boolean = false,
        val videoDownloadState: VideoDownloadState = VideoDownloadState.NotExist,
        val isDownloadStarting: Boolean = false,
        val downloadLoading: Boolean = false,
    ) {
        val isDownloadedVideo = videoDownloadState.isDownloaded()
        val isExistInPausedDownloadList = videoDownloadState.isExistInPausedDownloadList()
        val isExistInDownloadingList = videoDownloadState.isExistInDownloadingList()
        val isLoading = videosListState.isLoading || videosState.isLoading
    }

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event

        data object NotLoggedIn : Event

        data object NavigateToDownload : Event
    }

    sealed class VideoDownloadState {
        object Completed : VideoDownloadState()

        object Paused : VideoDownloadState()

        object IsDownloading : VideoDownloadState()

        object NotExist : VideoDownloadState()

        fun isDownloaded(): Boolean = this is Completed

        fun isExistInPausedDownloadList(): Boolean = this is Paused

        fun isExistInDownloadingList(): Boolean = this is IsDownloading
    }

    fun clearErrorState() {
        setState { copy(isServerError = false, isInternetError = false, isNoData = false) }
    }

    fun clearIsPermitToDownload() {
        setState { copy(isPermitToDownload = false) }
    }

    fun showDownloadDialog() {
        setState { copy(showDownloadDialog = true) }
    }

    fun hidesDownloadDialog() {
        setState {
            copy(
                showDownloadDialog = false,
                showExistInDownloadingList = false,
                showExistInPausedDownloadList = false,
            )
        }
    }

    fun setSeasonId(id: Long) {
        setState { copy(seasonId = id) }
        onLaunch()
    }

    fun setSelectedEpisodeId(id: Long) {
        setState { copy(seasonId = id) }
        getVideoData()
    }

    fun onLaunch() {
        clearErrorState()
        getEpisodeVideoList()
        getVideoData()
        observeDownloads()
    }

    private fun getVideoData() {
        currentState.seasonId ?: return
        loadResult(
            state = currentState.videosState,
            call = { getVideoUseCase(currentState.seasonId!!) },
            result = {
                setState { copy(videosState = it) }
                it.onData { data ->
                    checkVideoDownloaded(data.entityId)
                    setState {
                        copy(
                            detail = data.toFilmDetailModel(),
                            banner = if (data.desktopCover.isNullOrBlank()) data.thumbnail else data.desktopCover,
                            video = data.toPresentation(),
                        )
                    }
                    getFavFromDb()
                }
                it.onError { e -> handleError(e.error) }
            },
        )
    }

    private fun checkVideoDownloaded(entityId: Long) {
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                val isVideoDownloaded = downloads.any { it.toVideoItemModel().videoId == entityId }
                setState { copy(isVideoDownloaded = isVideoDownloaded) }
            }
        }
    }

    fun startDownload() {
        val videoModel = currentState.video ?: return
        viewModelScope.launch {
            if (currentState.isDownloadStarting) return@launch
            setState { copy(isDownloadStarting = true, downloadLoading = true) }
            sendEvent(Event.Toast(VidzyToastModel(textRes = R.string.single_download_is_started)))
            try {
                val handshakeSuccess =
                    startDownloadUseCase(
                        videoModel = videoModel.toDomain(),
                        downloadUrl = RuntimeConfig.env.videoBaseUrl + videoModel.videoHash,
                        flavor = BuildConfig.FLAVOR,
                    )
                if (!handshakeSuccess) {
                    setState { copy(isDownloadStarting = true, downloadLoading = false) }
                    return@launch
                }
                setState { copy(downloadLoading = false) }
                sendEvent(Event.NavigateToDownload)
            } catch (_: Exception) {
                setState { copy(downloadLoading = false) }
            } finally {
                setState { copy(isDownloadStarting = false) }
            }
        }
    }

    fun resumeDownload() {
        val videoModel = currentState.video ?: return
        hidesDownloadDialog()
        resumeDownloadUseCase(videoModel.entityId, BuildConfig.FLAVOR)
    }

    fun pauseDownload() {
        val videoModel = currentState.video ?: return
        hidesDownloadDialog()
        pauseDownloadUseCase(videoModel.entityId)
    }

    private fun getEpisodeVideoList() {
        loadResult(
            state = currentState.videosListState,
            call = { getEpisodesOfSeasonUseCase(currentState.seasonId!!) },
            result = {
                setState { copy(videosListState = it) }
                it.onData { data ->
                    if (data.isEmpty()) setState { copy(isNoData = true) }
                    else
                        setState {
                            copy(videosList = data.map { it.toVideoItemModel() }.toImmutableList())
                        }
                }
                it.onError { e -> handleError(error = e.error) }
            },
        )
    }

    /** Fav & unFav */
    private fun isVideoFaved(): Boolean = currentState.video!!.isFaved

    fun switchFavStatus() {
        if (currentState.favoriteState.isLoading) {
            sendEvent(
                Event.Toast(
                    VidzyToastModel(textRes = R.string.please_wait, state = VidzyToastState.Error)
                )
            )
            return
        }

        if (isVideoFaved()) removeFromFavourites() else addToFavourites()
    }

    private fun addToFavourites() {
        loadResult(
            state = currentState.favoriteState,
            call = {
                addToFavoritesUseCase(currentState.video!!.entityId, currentState.video!!.postId)
            },
            result = {
                setState { copy(favoriteState = it) }
                it.onData {
                    setState {
                        copy(
                            favedStateSwitched = true,
                            video = video?.copy(isFaved = true),
                            detail = detail?.copy(isFaved = true),
                        )
                    }
                    sendEvent(
                        Event.Toast(VidzyToastModel(textRes = R.string.video_added_to_favourite))
                    )
                }
                it.onError { e -> handleError(e.error) }
            },
        )
    }

    private fun getFavFromDb() {
        viewModelScope.launch(Dispatchers.IO) {
            when (isFavUseCase(currentState.video!!.postId)) {
                true -> {
                    setState {
                        copy(
                            favedStateSwitched = true,
                            video = video?.copy(isFaved = true),
                            detail = detail?.copy(isFaved = true),
                        )
                    }
                }

                false -> {
                    setState {
                        copy(
                            favedStateSwitched = false,
                            video = video?.copy(isFaved = false),
                            detail = detail?.copy(isFaved = false),
                        )
                    }
                }
            }
        }
    }

    private fun removeFromFavourites() {
        loadResult(
            state = currentState.favoriteState,
            call = {
                removeFromFavoritesUseCase(
                    currentState.video!!.entityId,
                    currentState.video!!.postId,
                )
            },
            result = {
                setState { copy(favoriteState = it) }
                it.onData {
                    setState {
                        copy(
                            favedStateSwitched = false,
                            video = video?.copy(isFaved = false),
                            detail = detail?.copy(isFaved = false),
                        )
                    }
                    sendEvent(
                        Event.Toast(
                            VidzyToastModel(
                                textRes = R.string.video_remove_from_favourite,
                                state = VidzyToastState.Error,
                            )
                        )
                    )
                }
                it.onError { e -> handleError(e.error) }
            },
        )
    }

    fun handleClickOnDownloadButton() {
        if (currentState.isDownloadedVideo) {
            sendEvent(
                Event.Toast(VidzyToastModel(textRes = R.string.activity_single_already_download))
            )
            return
        }

        if (currentState.isExistInPausedDownloadList) {
            setState { copy(showExistInPausedDownloadList = true) }
            return
        }

        if (currentState.isExistInDownloadingList) {
            setState { copy(showExistInDownloadingList = true) }
            return
        }

        getDownloadDetail()
    }

    private fun getDownloadDetail() {
        hidesDownloadDialog()
        currentState.video?.let { videoModel ->
            val entityId =
                if (currentState.detail?.entityId != currentState.seasonId) videoModel.entityId
                else currentState.videosList[0].videoId

            loadResult(
                state = currentState.downloadRequestState,
                call = { downloadRequestUseCase(entityId, BuildConfig.FLAVOR) },
                result = {
                    setState { copy(downloadRequestState = it) }
                    it.onData { data ->
                        setState {
                            copy(
                                isPermitToDownload = data,
                                videoDownloadState = VideoDownloadState.IsDownloading,
                            )
                        }
                        startDownload()
                    }
                    it.onError { e -> handleError(e.error) }
                },
            )
        }
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                val entityId = currentState.video?.entityId ?: return@collect
                val download = downloads.firstOrNull { it.toVideoItemModel().videoId == entityId }
                setState {
                    copy(
                        videoDownloadState =
                            download?.let {
                                toVideoDownloadState(it.toDownloadUiModel().downloadState)
                            } ?: VideoDownloadState.NotExist
                    )
                }
            }
        }
    }

    private fun toVideoDownloadState(download: DownloadStateUiModel?): VideoDownloadState {
        return when (download) {
            DownloadStateUiModel.DOWNLOAD_COMPLETED -> VideoDownloadState.Completed
            DownloadStateUiModel.IS_DOWNLOADING -> VideoDownloadState.IsDownloading
            DownloadStateUiModel.IS_PAUSED -> VideoDownloadState.Paused
            else -> VideoDownloadState.Paused
        }
    }

    private fun handleError(error: Error? = null) {
        when (error) {
            is Error.NotLoggedIn,
            is Error.TokenExpired -> sendEvent(Event.NotLoggedIn)

            is Error.Internet -> setState { copy(isInternetError = true) }
            is Error.EmptyResult -> setState { copy(isNoData = true) }
            is Error.NotFound -> setState { copy(isNoData = true) }
            is Error.NoCache -> setState { copy(isNoData = true) }
            is Error.ServerError -> {
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(text = error.message, state = VidzyToastState.Error)
                    )
                )
            }

            is Error.AccessDenied ->
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(
                            textRes = R.string.download_needed_subscription,
                            state = VidzyToastState.Error,
                        )
                    )
                )

            else -> setState { copy(isServerError = true) }
        }
    }
}
