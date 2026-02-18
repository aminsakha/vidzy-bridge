package ir.vidzy.tv.movie

import android.util.Log
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.tonyodev.fetch2.Download
import ir.tonyodev.fetch2.Fetch
import ir.tonyodev.fetch2.FetchListener
import ir.tonyodev.fetch2core.DownloadBlock
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.favorite.AddToFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.IsFavUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import ir.vidzy.domain.usecase.video.GetRelatedVideosPagingUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.download.DownloadForegroundService
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.ActivityInfoModel
import ir.vidzy.tv.coreUi.model.FilmDetailModel
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.model.toFilmDetailModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesDetailViewModel @Inject constructor(
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getRelatedVideosPagingUseCase: GetRelatedVideosPagingUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val isFavUseCase: IsFavUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val downloadRequestUseCase: DownloadRequestUseCase,
    private val eventManager: EventManager,
    private val fetch: Fetch
) : BaseViewModel<MoviesDetailViewModel.State, MoviesDetailViewModel.Event>(State()),
    FetchListener {

    data class State(
        val video: VideoModel? = null,
        val videoState: UiState<Video> = UiState.NotLoaded,
        val detail: FilmDetailModel? = null,
        val videoId: Long = 0,
        val relativeVideos: MutableStateFlow<PagingData<VideoModel>> = MutableStateFlow(PagingData.empty()),
        val activityInfoModel: ActivityInfoModel? = null,
        val isActivityInfoIsLoading: Boolean = false,
        val favedStateSwitched: Boolean = false,
        val needPremiumSubscriptionToWatch: Boolean = false,
        val needTryAgainToWatch: Boolean = false,
        val isServerError: Boolean = false,
        val isInternetError: Boolean = false,
        val isNoData: Boolean = false,
        val registerVideoState: UiState<Stream> = UiState.NotLoaded,
        val favoriteState: UiState<Unit> = UiState.NotLoaded,
        val showDownloadDialog: Boolean = false,
        val downloadRequestState: UiState<Boolean> = UiState.NotLoaded,
        val isPermitToDownload: Boolean = false,
        val showExistInPausedDownloadList: Boolean = false,
        val showExistInDownloadingList: Boolean = false,
        val isVideoDownloaded: Boolean = false,
        val videoDownloadState: VideoDownloadState = VideoDownloadState.NotExist,
    ) {
        val isVideoFaved: Boolean = video?.isFaved ?: false

        val isDownloadedVideo = videoDownloadState.isDownloaded()
        val isExistInPausedDownloadList = videoDownloadState.isExistInPausedDownloadList()
        val isExistInDownloadingList = videoDownloadState.isExistInDownloadingList()
    }

    sealed interface Event {
        data object NotLoggedIn : Event
        data class Toast(val message: KidzyToastModel) : Event
    }

    sealed class VideoDownloadState {
        object Completed : VideoDownloadState()
        object Paused : VideoDownloadState()
        object IsDownloading : VideoDownloadState()
        object NotExist : VideoDownloadState()

        fun isDownloaded(): Boolean =
            this is Completed

        fun isExistInPausedDownloadList(): Boolean = this is Paused

        fun isExistInDownloadingList(): Boolean = this is IsDownloading
    }

    fun clearErrorState() {
        setState {
            copy(
                isServerError = false,
                isInternetError = false,
                isNoData = false
            )
        }
    }

    fun clearIsPermitToDownload() {
        setState { copy(isPermitToDownload = false) }
    }

    fun showDownloadDialog() {
        setState { copy(showDownloadDialog = true) }
    }

    fun hidesDownloadDialog() {
        setState { copy(showDownloadDialog = false) }
    }

    fun setVideoId(videoId: Long) {
        setState { copy(videoId = videoId) }
        onLaunch()
    }

    // MediatorLiveData to combine A and B
    val userCanWatch: StateFlow<Pair<Boolean, Boolean>> =
        uiState
            .map { it.needTryAgainToWatch to it.needPremiumSubscriptionToWatch }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Lazily,
                initialValue = false to false
            )

    private var lastRegisterJob: Job? = null

    fun onLaunch() {
        clearErrorState()
        getVideoData()
    }

    /**
     * Video Detail
     */
    private fun getVideoData() {
        loadResult(
            state = currentState.videoState,
            call = { getVideoUseCase(currentState.videoId) },
            result = {
                setState { copy(videoState = it) }
                it.onData { data ->
                    checkVideoDownloaded(data.entityId)
                    setState {
                        copy(
                            video = data.toPresentation(),
                            detail = data.toFilmDetailModel(),
                            favedStateSwitched = data.isFaved,
                            needPremiumSubscriptionToWatch = data.videoHash.isNullOrEmpty()
                        )
                    }
                    checkWatchingAndGetRelativeVideos()
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
        )
    }

    private fun checkVideoDownloaded(entityId: Long) {
        fetch.getDownloads { downloads ->
            val isVideoDownloaded = downloads
                .any { it.toVideoItemModel().videoId == entityId }
            setState { copy(isVideoDownloaded = isVideoDownloaded) }
        }
    }

    fun checkWatchingAndGetRelativeVideos() {
        viewModelScope.launch {
            userCanWatch(currentState.video!!.entityId)
            getRelativeVideos()
            getActivityInfo()
            getFavFromDb()
        }
    }

    private fun userCanWatch(entityId: Long) {
        loadResult(
            state = currentState.registerVideoState,
            call = {
                registerVideoForStreamUseCase(entityId, "bazaar")
            },
            result = {
                setState { copy(registerVideoState = it) }
                it.onData {
                    setState {
                        copy(
                            needPremiumSubscriptionToWatch = false,
                            needTryAgainToWatch = false
                        )
                    }
                }
                it.onError { e ->
                    userCanWatchHandleError(e.error)
                }
            }
        )
    }

    private fun userCanWatchHandleError(error: Error) {
        when (error) {
            Error.NotLoggedIn -> {
                setState {
                    copy(
                        needPremiumSubscriptionToWatch = false,
                        needTryAgainToWatch = false
                    )
                }
            }

            Error.NotFound -> {
                setState {
                    copy(
                        needTryAgainToWatch = true
                    )
                }
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            textRes = R.string.movie_play_source_error_not_found,
                            state = KidzyToastState.Error
                        )

                    )
                )
            }

            Error.AccessDenied -> {
                setState {
                    copy(
                        needPremiumSubscriptionToWatch = true,
                    )
                }
            }

            else -> {
                eventManager.videoErrorEvent()
                setState {
                    copy(
                        needTryAgainToWatch = true
                    )
                }
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            textRes = R.string.movie_play_source_error,
                            state = KidzyToastState.Error
                        )
                    )
                )
            }
        }
    }

    private fun getActivityInfo() {
        setState { copy(isActivityInfoIsLoading = true) }
        loadResult(
            state = UiState.NotLoaded,
            call = {
                getUserProductInfoUseCase(currentState.video!!.entityId)
            },
            result = {
                it.onData { data ->
                    setState {
                        copy(
                            isActivityInfoIsLoading = false,
                            activityInfoModel = data.toPresentation()
                        )
                    }
                }
                it.onError {
                    setState { copy(isActivityInfoIsLoading = false) }
                }
            }
        )
    }

    private fun getRelativeVideos() {
        viewModelScope.launch {
            getRelatedVideosPagingUseCase(videoId = currentState.video!!.entityId)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    setState {
                        copy(
                            relativeVideos = MutableStateFlow(
                                pagingData.map { it.toPresentation() }
                            )
                        )
                    }
                }
        }
    }

    /**
     * Fav & unFav
     */
    fun switchFavStatus() {
        if (currentState.favoriteState.isLoading) {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.please_wait,
                        state = KidzyToastState.Error
                    )
                )
            )
            return
        }

        if (currentState.isVideoFaved)
            removeFromFavourites()
        else
            addToFavourites()
    }

    private fun addToFavourites() {
        loadResult(
            state = currentState.favoriteState,
            call = {
                addToFavoritesUseCase(
                    currentState.video!!.entityId,
                    currentState.video!!.postId
                )
            },
            result = {
                setState { copy(favoriteState = it) }
                it.onData {
                    setState {
                        copy(
                            favedStateSwitched = true,
                            video = video?.copy(
                                isFaved = true
                            ),
                            detail = detail?.copy(
                                isFaved = true
                            )
                        )
                    }
                    sendEvent(
                        Event.Toast(
                            KidzyToastModel(
                                textRes = R.string.video_added_to_favourite
                            )
                        )
                    )
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
        )
    }

    private fun getFavFromDb() {
        viewModelScope.launch(Dispatchers.IO) {
            when (isFavUseCase(currentState.video!!.postId)) {
                true -> {
                    setState {
                        copy(
                            favedStateSwitched = true,
                            video = video?.copy(
                                isFaved = true
                            ),
                            detail = detail?.copy(
                                isFaved = true
                            )
                        )
                    }
                }

                false -> {
                    setState {
                        copy(
                            favedStateSwitched = false, video = video?.copy(
                                isFaved = false
                            ),
                            detail = detail?.copy(
                                isFaved = false
                            )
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
                    currentState.video!!.postId
                )
            },
            result = {
                setState { copy(favoriteState = it) }
                it.onData {
                    setState {
                        copy(
                            favedStateSwitched = false,
                            video = video?.copy(
                                isFaved = false
                            ),
                            detail = detail?.copy(
                                isFaved = false
                            )
                        )
                    }
                    sendEvent(
                        Event.Toast(
                            KidzyToastModel(
                                textRes = R.string.video_remove_from_favourite,
                                state = KidzyToastState.Error
                            )
                        )
                    )
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
        )
    }

    fun handleClickOnDownloadButton() {
        if (currentState.isDownloadedVideo) {
            sendEvent(Event.Toast(KidzyToastModel(textRes = R.string.activity_single_already_download)))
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
            loadResult(
                state = currentState.downloadRequestState,
                call = {
                    downloadRequestUseCase(
                        videoModel.entityId, "bazaar" /*BuildConfig.FLAVOR*/
                    )
                },
                result = {
                    setState { copy(downloadRequestState = it) }
                    it.onData { data ->
                        setState {
                            copy(
                                isPermitToDownload = data,
                                videoDownloadState = VideoDownloadState.IsDownloading
                            )
                        }
                    }
                    it.onError { e ->
                        Log.d("DownloadHelper", "getDownloadDetail  : msg ${e.error}")
                        handleError(e.error)
                    }
                }
            )
        }
    }

    private fun handleError(error: Error) {
        when (error) {
            is Error.NotLoggedIn, Error.TokenExpired -> sendEvent(Event.NotLoggedIn)
            is Error.Internet -> setState { copy(isInternetError = true) }
            is Error.EmptyResult -> setState { copy(isNoData = true) }
            is Error.NotFound -> setState { copy(isNoData = true) }
            is Error.NoCache -> setState { copy(isNoData = true) }
            is Error.ServerError -> {
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            text = error.message,
                            state = KidzyToastState.Error
                        )
                    )
                )
                setState { copy(isServerError = true) }
            }
            is Error.AccessDenied -> sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.download_needed_subscription,
                        state = KidzyToastState.Error
                    )
                )
            )
            else -> setState { copy(isServerError = true) }
        }
    }

    /**
     * download listeners
     */
    override fun onAdded(download: Download) {
        Logger.d("single_download", "onAdded")
    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        Logger.d("single_download", "onQueued")
    }

    override fun onWaitingNetwork(download: Download) {
        Logger.d("single_download", "onWaitingNetwork")
    }

    override fun onCompleted(download: Download) {
        Logger.d("single_download", "onCompleted")
        checkVideoDownloaded(currentState.video!!.entityId)
        if (isTheSame(currentState.video, download))
            setState { copy(videoDownloadState = VideoDownloadState.Completed) }
    }

    override fun onError(
        download: Download,
        error: ir.tonyodev.fetch2.Error,
        throwable: Throwable?
    ) {
        Logger.d("single_download", "onError")
        if (isTheSame(currentState.video, download))
            setState { copy(videoDownloadState = VideoDownloadState.Paused) }
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        Logger.d("single_download", "onDownloadBlockUpdated")
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        Logger.d("single_download", "onStarted")
        if (isTheSame(currentState.video, download)) {
            setState {
                copy(
                    videoDownloadState = VideoDownloadState.IsDownloading,
                    video = currentState.video?.copy(downloadId = download.id)
                )
            }
        }
    }

    override fun onProgress(
        download: Download,
        etaInMilliSeconds: Long,
        downloadedBytesPerSecond: Long
    ) {
        Logger.d("single_download", "onProgress")
        if (isTheSame(currentState.video, download)) {
            setState {
                copy(
                    videoDownloadState = VideoDownloadState.IsDownloading,
                    video = currentState.video?.copy(downloadId = download.id)
                )
            }
        }
    }

    override fun onPaused(download: Download) {
        Logger.d("single_download", "onPaused")
        if (isTheSame(currentState.video, download))
            setState { copy(videoDownloadState = VideoDownloadState.Paused) }
    }

    override fun onResumed(download: Download) {
        Logger.d("single_download", "onResumed")
    }

    override fun onCancelled(download: Download) {
        Logger.d("single_download", "onCancelled")
    }

    override fun onRemoved(download: Download) {
        Logger.d("single_download", "onRemoved")
    }

    override fun onDeleted(download: Download) {
        Logger.d("single_download", "onDeleted")
    }

    private fun isTheSame(videoModel: VideoModel?, download: Download): Boolean {
        if (videoModel == null) return false
        val entityId = download.extras.getString(DownloadForegroundService.ENTITY_ID, "").toLong()
        return videoModel.entityId == entityId
    }

}