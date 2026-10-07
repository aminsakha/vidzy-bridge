package ir.vidzy.app.feature.movies.single

import android.net.Uri
import androidx.annotation.OptIn
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.model.DownloadStateUiModel
import ir.vidzy.app.feature.download.model.toDownloadUiModel
import ir.vidzy.app.feature.movies.single.MovieDetailsContract.Effect.ShareMovie
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.toDomain
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.model.toVideoUiModel
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.runtime.RuntimeConfig
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.favorite.AddToFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.IsFavUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import ir.vidzy.domain.usecase.subscription.SaveSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.DislikeProductToggleActionUseCase
import ir.vidzy.domain.usecase.video.GetRelatedVideosUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.LikeProductToggleActionUseCase
import ir.vidzy.domain.usecase.video.UserCanWatchUseCase
import ir.vidzy.downloader.domain.usecase.DownloadsListUseCase
import ir.vidzy.downloader.domain.usecase.PauseDownloadUseCase
import ir.vidzy.downloader.domain.usecase.ResumeDownloadUseCase
import ir.vidzy.downloader.domain.usecase.StartDownloadUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailsViewModel @Inject constructor(
    private val getVideoUseCase: GetVideoUseCase,
    private val getRelatedVideosUseCase: GetRelatedVideosUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val userCanWatchUseCase: UserCanWatchUseCase,
    private val likeProductToggleActionUseCase: LikeProductToggleActionUseCase,
    private val dislikeProductToggleActionUseCase: DislikeProductToggleActionUseCase,
    private val isFavUseCase: IsFavUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val saveSubscriptionTimeEndsUseCase: SaveSubscriptionTimeEndsUseCase,
    private val downloadRequestUseCase: DownloadRequestUseCase,
    private val downloadsListUseCase: DownloadsListUseCase,
    private val startDownloadUseCase: StartDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<MovieDetailsContract.State, MovieDetailsContract.Action, MovieDetailsContract.Effect>(
    MovieDetailsContract.State()
) {

    // Reactions can finish after this screen is closed, independently of UI and playback jobs.
    private val reactionScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var registerVideoJob: Job? = null

    override fun onAction(action: MovieDetailsContract.Action) {
        when (action) {
            MovieDetailsContract.Action.OnBackClicked ->
                emitSideEffect(MovieDetailsContract.Effect.NavigateToBack)
            is MovieDetailsContract.Action.OnPlayVideoClicked -> userCanWatch()
            is MovieDetailsContract.Action.OnLaunch -> onLaunch(action.movieId, action.source)
            MovieDetailsContract.Action.OnDisLikeOrRemoveClicked -> dislikeOrRemoveProduct()
            MovieDetailsContract.Action.OnLikeOrRemoveClicked -> likeOrRemoveProduct()
            MovieDetailsContract.Action.OnFavoriteClicked -> switchFavStatus()
            MovieDetailsContract.Action.OnDownloadClick -> handleClickOnDownloadButton()
            MovieDetailsContract.Action.DismissDialog -> dismissDialog()
            MovieDetailsContract.Action.StartDownload -> viewModelScope.launch { startDownload() }
            MovieDetailsContract.Action.OnLoginClicked ->
                emitSideEffect(MovieDetailsContract.Effect.NavigateToLogin)

            MovieDetailsContract.Action.PauseDownloadVideo -> pauseDownload()
            MovieDetailsContract.Action.ResumeDownloadVideo -> resumeDownload()
            is MovieDetailsContract.Action.OnShareClicked ->
                emitSideEffect(
                    ShareMovie(
                        action.title,
                        action.entityId
                    )
                )

            is MovieDetailsContract.Action.GetPaymentData -> extractionDataFromPaymentUri(action.uri)
            MovieDetailsContract.Action.ShowSubscription -> {
                sendSubscriptionViewEvent()
                emitSideEffect(MovieDetailsContract.Effect.NavigateToSubscription)
            }

            MovieDetailsContract.Action.OnMoreItemClicked ->
                emitSideEffect(MovieDetailsContract.Effect.NavigateToMoviesList)
        }
    }

    init {
        observeDownloads()
    }

    private fun onLaunch(movieId: Long, source: SourceScreens) {
        updateUiState {
            copy(
                movieId = movieId,
                eventSourceScreen = source
            )
        }
        getVideoData()
        getRelativeVideos()
        getActivityInfo()
    }

    private fun dismissDialog() {
        updateUiState {
            copy(
                needDownloadConformation = false,
                needDownloadPremiumService = false,
                showLoginDialog = false,
                existInPausedDownload = false,
                existInDownloading = false
            )
        }
    }

    /** product info */
    private fun getVideoData() {
        val movieId = uiState.value.movieId ?: return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            try {
                when (val result = getVideoUseCase(movieId)) {
                    is Result.Success -> {
                        val data = result.data.toPresentation()
                        if (data.videoHash.isNullOrEmpty())
                            emitSideEffect(MovieDetailsContract.Effect.ShowError(UiText.StringResource(R.string.single_activity_need_subscription)))
                        updateUiState {
                            copy(
                                isFave = data.isFaved,
                                movie = data
                            )
                        }
                        sendVideoDetailViewEvent(
                            contentTitle = data.title,
                            contentType = data.type.name.lowercase(),
                            source = uiState.value.eventSourceScreen
                        )
                        getFavFromDb()
                    }

                    is Result.Error -> handleError(result.error)

                }
            } finally {
                updateUiState { copy(isLoading = false) }
            }
        }
    }

    private fun getRelativeVideos() {
        val movieId = uiState.value.movieId ?: return

        viewModelScope.launch {
            updateUiState { copy(isSuggestedMoviesLoading = true) }
            try {
                when (
                    val result = getRelatedVideosUseCase(movieId, 1)
                ) {
                    is Result.Success -> updateUiState {
                        copy(
                            suggestedMoviesList = result.data.map { it.toPresentation() }
                                .toImmutableList(),
                            isEmptySuggestedList = false
                        )
                    }

                    is Result.Error ->
                        updateUiState { copy(isEmptySuggestedList = true) }
                }
            } finally {
                updateUiState { copy(isSuggestedMoviesLoading = false) }
            }
        }
    }

    private fun getActivityInfo() {
        val movieId = uiState.value.movieId ?: return
        viewModelScope.launch {
            updateUiState { copy(isActivityInfoLoading = true) }
            try {
                when (val result = getUserProductInfoUseCase(movieId)) {
                    is Result.Success ->
                        updateUiState { copy(movieInfo = result.data.toPresentation()) }

                    else -> {}
                }
            } finally {
                updateUiState { copy(isActivityInfoLoading = false) }
            }
        }
    }

    /** Like or dislike */
    private fun likeOrRemoveProduct() {
        val movieInfo = uiState.value.movieInfo ?: return
        val updatedInfo = if (movieInfo.liked) movieInfo.removeLike() else movieInfo.like()
        updateUiState { copy(movieInfo = updatedInfo) }
        reactionScope.launch {
            try {
                likeProductToggleActionUseCase(
                    postId = movieInfo.postId,
                    isLiked = movieInfo.liked,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun dislikeOrRemoveProduct() {
        val movieInfo = uiState.value.movieInfo ?: return
        val updatedInfo = if (movieInfo.disliked) movieInfo.removeDisLike() else movieInfo.disLike()
        updateUiState { copy(movieInfo = updatedInfo) }
        reactionScope.launch {
            try {
                dislikeProductToggleActionUseCase(
                    postId = movieInfo.postId,
                    isDisliked = movieInfo.disliked,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    /** Fav & unFave */
    private fun getFavFromDb() {
        val movie = uiState.value.movie ?: return
        viewModelScope.launch {
            if (isFavUseCase(movie.postId)) updateUiState { copy(isFave = true) }
            else updateUiState { copy(isFave = false) }
        }
    }

    private fun switchFavStatus() {
        if (uiState.value.isFave) removeFromFavourites()
        else addToFavourites()
    }

    private fun addToFavourites() {
        val movie = uiState.value.movie ?: return
        updateUiState { copy(isFave = true) }
        sendFavoriteAddedEvent(movie.title, movie.type.name.lowercase())
        emitSideEffect(MovieDetailsContract.Effect.ShowMessage(UiText.StringResource(R.string.video_added_to_favourite)))
        reactionScope.launch {
            try {
                addToFavoritesUseCase(movie.entityId, movie.postId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun removeFromFavourites() {
        val movie = uiState.value.movie ?: return
        updateUiState { copy(isFave = false) }
        sendRemoveFavoriteEvent(movie.title, movie.type.name.lowercase())
        emitSideEffect(MovieDetailsContract.Effect.ShowMessage(UiText.StringResource(R.string.video_remove_from_favourite)))
        reactionScope.launch {
            try {
                removeFromFavoritesUseCase(movie.entityId, movie.postId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    /** play */
    private fun userCanWatch() {
        registerVideoJob = viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            try {
                val movie = uiState.value.movie ?: return@launch
                if (uiState.value.isDownloadedVideo) {
                    emitSideEffect(MovieDetailsContract.Effect.NavigateToOfflinePlayer(movie))
                    return@launch
                }

                when (val result = userCanWatchUseCase(movie.entityId, BuildConfig.FLAVOR)) {
                    is Result.Success -> {
                        if (result.data) {
                            emitSideEffect(MovieDetailsContract.Effect.NavigateToOnlinePlayer(movie.entityId))
                            return@launch
                        }
                        emitSideEffect(MovieDetailsContract.Effect.ShowError(UiText.StringResource(R.string.single_activity_need_subscription)))
                    }

                    is Result.Error -> {
                        emitSideEffect(MovieDetailsContract.Effect.ShowError(result.error.toUiText()))
                        when (result.error) {
                            Error.AccessDenied ->
                                emitSideEffect(
                                    MovieDetailsContract.Effect.ShowError(
                                        UiText.StringResource(
                                            R.string.single_activity_need_subscription
                                        )
                                    )
                                )

                            Error.NotLoggedIn ->
                                updateUiState { copy(showLoginDialog = true) }

                            else ->
                                updateUiState { copy(needTryAgainToWatch = true) }
                        }
                    }
                }
            } finally {
                updateUiState { copy(isLoading = false) }
            }
        }
    }

    /** download */
    private fun getDownloadDetail() {
        val movie = uiState.value.movie ?: return
        viewModelScope.launch {
            if (uiState.value.isDownloadRequestLoading) return@launch
            updateUiState { copy(isDownloadRequestLoading = true) }
            try {
                when (val result = downloadRequestUseCase(movie.entityId, BuildConfig.FLAVOR)) {
                    is Result.Success -> {
                        if (result.data) {
                            updateUiState { copy(needDownloadConformation = true) }
                        }
                    }

                    is Result.Error -> {
                        when (result.error) {
                            Error.AccessDenied ->
                                updateUiState { copy(needDownloadPremiumService = true) }

                            else -> handleError(result.error)
                        }
                    }
                }
            } finally {
                updateUiState { copy(isDownloadRequestLoading = false) }
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun observeDownloads() {
        val movie = uiState.value.movie ?: return
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                val download =
                    downloads.firstOrNull { it.toVideoUiModel().entityId == movie.entityId }
                updateUiState {
                    copy(
                        videoDownloadState = download?.let {
                            toVideoDownloadState(it.toDownloadUiModel().downloadState)
                        } ?: MovieDetailsContract.VideoDownloadState.NotExist
                    )
                }
            }
        }
    }

    private fun toVideoDownloadState(download: DownloadStateUiModel?): MovieDetailsContract.VideoDownloadState {
        return when (download) {
            DownloadStateUiModel.DOWNLOAD_COMPLETED -> MovieDetailsContract.VideoDownloadState.Completed
            DownloadStateUiModel.IS_DOWNLOADING -> MovieDetailsContract.VideoDownloadState.IsDownloading
            DownloadStateUiModel.IS_PAUSED -> MovieDetailsContract.VideoDownloadState.Paused
            else -> MovieDetailsContract.VideoDownloadState.Paused
        }
    }

    private suspend fun startDownload() {
        if (uiState.value.isDownloadRequestLoading) return
        val movie = uiState.value.movie ?: return
        updateUiState { copy(isDownloadRequestLoading = true) }
        try {
            updateUiState {
                copy(videoDownloadState = MovieDetailsContract.VideoDownloadState.IsDownloading)
            }
            emitSideEffect(
                MovieDetailsContract.Effect.ShowMessage(
                    UiText.StringResource(R.string.single_download_is_started)
                )
            )
            val handshakeSuccess =
                startDownloadUseCase(
                    videoModel = movie.toDomain(),
                    downloadUrl = RuntimeConfig.env.videoBaseUrl + movie.videoHash,
                    flavor = BuildConfig.FLAVOR,
                )
            if (!handshakeSuccess) return
            emitSideEffect(MovieDetailsContract.Effect.NavigateToDownload)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        } finally {
            updateUiState { copy(isDownloadRequestLoading = false) }
        }
    }

    private fun resumeDownload() {
        val movieId = uiState.value.movie?.entityId ?: return
        resumeDownloadUseCase(movieId, BuildConfig.FLAVOR)
    }

    private fun pauseDownload() {
        val movieId = uiState.value.movie?.entityId ?: return
        pauseDownloadUseCase(movieId)
    }

    private fun handleClickOnDownloadButton() {
        if (uiState.value.isDownloadRequestLoading) return
        if (uiState.value.isDownloadedVideo) {
            emitSideEffect(MovieDetailsContract.Effect.ShowMessage(UiText.StringResource(R.string.activity_single_already_download)))
            return
        }

        if (uiState.value.isExistInPausedDownloadList) {
            updateUiState { copy(existInPausedDownload = true) }
            return
        }

        if (uiState.value.isExistInDownloadingList) {
            updateUiState { copy(existInDownloading = true) }
            return
        }

        getDownloadDetail()
    }

    /** handle payment */
    private var lastReportedPaymentUri: String? = null

    private fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        val entityId: String? = paymentUri?.getQueryParameter("entityId")
        updateUiState { copy(movieId = entityId?.toLong()) }
        val isSuccess = (!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()
        if (paymentUri != null && lastReportedPaymentUri != paymentUri.toString()) {
            lastReportedPaymentUri = paymentUri.toString()
            sendEventUseCase(
                AppAnalyticsEvents.SubscriptionPurchaseResult(
                    planName = paymentUri.getQueryParameter("name")
                        ?: paymentUri.getQueryParameter("plan_id")
                        ?: "Unknown",
                    marketType = paymentUri.getQueryParameter("payment_method") ?: BuildConfig.FLAVOR,
                    isSuccess = isSuccess,
                    errorMessage =
                        if (isSuccess) ""
                        else paymentUri.getQueryParameter("error_type")
                            ?: paymentUri.getQueryParameter("error")
                            ?: "payment_failed",
                )
            )
        }
        if (isSuccess) {
            secondsLeft?.let { saveSubscriptionTimeEndsUseCase(it.toInt() * 1000L) }
            uiState.value.movie?.let { getVideoData() }
            emitSideEffect(MovieDetailsContract.Effect.ShowMessage(UiText.StringResource(R.string.subscription_plan_activated)))
        } else {
            emitSideEffect(MovieDetailsContract.Effect.ShowMessage(UiText.StringResource(R.string.subscription_plan_canceled)))
        }
    }

    /** error handling */
    fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            updateUiState { copy(showLoginDialog = true) }
        else
            emitSideEffect(MovieDetailsContract.Effect.ShowError(error.toUiText()))
    }

    /** send events */
    private fun sendVideoDetailViewEvent(
        contentTitle: String,
        contentType: String,
        source: SourceScreens
    ) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = source,
            )
        )
    }

    private fun sendFavoriteAddedEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(AppAnalyticsEvents.FavoriteAdd(contentTitle, contentType))
    }

    private fun sendSubscriptionViewEvent() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.DOWNLOAD_GATE))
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
