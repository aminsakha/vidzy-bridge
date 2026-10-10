package ir.vidzy.app.feature.serial.serialsingle

import android.net.Uri
import androidx.lifecycle.viewModelScope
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
import ir.vidzy.app.feature.serial.serialsingle.SingleSerialContract.Effect.ShareSerial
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
import ir.vidzy.domain.usecase.serial.GetEpisodesOfSeasonUseCase
import ir.vidzy.domain.usecase.subscription.SaveSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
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
class SingleSerialViewModel @Inject constructor(
    private val getVideoUseCase: GetVideoUseCase,
    private val getEpisodesOfSeasonUseCase: GetEpisodesOfSeasonUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val userCanWatchUseCase: UserCanWatchUseCase,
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
) : MviViewModel<SingleSerialContract.State, SingleSerialContract.Action, SingleSerialContract.Effect>(
    SingleSerialContract.State()
) {

    private val reactionScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var registerVideoJob: Job? = null

    override fun onAction(action: SingleSerialContract.Action) {
        when (action) {
            SingleSerialContract.Action.OnBackClicked -> emitSideEffect(SingleSerialContract.Effect.NavigateToBack)

            is SingleSerialContract.Action.OnLaunch -> onLaunch(
                action.serialId,
                action.source,
                action.seasonId
            )

            SingleSerialContract.Action.DismissDialog -> dismissDialog()
            is SingleSerialContract.Action.GetPaymentData -> extractionDataFromPaymentUri(action.uri)
            SingleSerialContract.Action.OnDownloadClick -> handleClickOnDownloadButton()
            SingleSerialContract.Action.OnFavoriteClicked -> switchFavStatus()
            SingleSerialContract.Action.OnLoginClicked -> emitSideEffect(SingleSerialContract.Effect.NavigateToLogin)
            is SingleSerialContract.Action.OnPlayVideoClicked -> userCanWatch()
            is SingleSerialContract.Action.OnShareClicked -> emitSideEffect(
                ShareSerial(
                    action.title, action.entityId
                )
            )

            SingleSerialContract.Action.PauseDownloadVideo -> pauseDownload()
            SingleSerialContract.Action.ResumeDownloadVideo -> resumeDownload()
            SingleSerialContract.Action.StartDownload -> viewModelScope.launch { startDownload() }
            SingleSerialContract.Action.ShowSubscription -> {
                sendSubscriptionViewEvent()
                emitSideEffect(SingleSerialContract.Effect.NavigateToSubscription)
            }

            is SingleSerialContract.Action.OnEpisodeItemClicked -> onLaunch(
                serialId = action.id,
                source = SourceScreens.DETAIL,
                seasonId = uiState.value.seasonId ?: 0
            )
        }
    }

    init {
        observeDownloads()
    }

    private fun onLaunch(serialId: Long, source: SourceScreens, seasonId: Long) {
        updateUiState {
            copy(
                serialId = serialId, eventSourceScreen = source, seasonId = seasonId
            )
        }
        getVideoData()
        getActivityInfo()
        getEpisodesOfSeason()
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
        val serialId = uiState.value.serialId ?: return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            try {
                when (val result = getVideoUseCase(serialId)) {
                    is Result.Success -> {
                        val data = result.data.toPresentation()
                        if (data.videoHash.isNullOrEmpty()) emitSideEffect(
                            SingleSerialContract.Effect.ShowError(
                                UiText.StringResource(R.string.single_activity_need_subscription)
                            )
                        )
                        updateUiState {
                            copy(
                                isFave = data.isFaved, serial = data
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

    private fun getEpisodesOfSeason() {
        val seasonId = uiState.value.seasonId ?: return
        viewModelScope.launch {
            updateUiState { copy(isSerialEpisodeLoading = true) }
            try {
                when (val result = getEpisodesOfSeasonUseCase(seasonId)) {
                    is Result.Success ->
                        updateUiState {
                            copy(
                                seriaEpisodeList = result.data.map { it.toPresentation() }
                                    .toImmutableList(),
                            )
                        }

                    is Result.Error -> handleError(result.error)
                }
            } finally {
                updateUiState { copy(isSerialEpisodeLoading = false) }
            }
        }
    }

    private fun getActivityInfo() {
        val serialId = uiState.value.serialId ?: return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            try {
                when (val result = getUserProductInfoUseCase(serialId)) {
                    is Result.Success -> updateUiState { copy(serialInfo = result.data.toPresentation()) }

                    else -> {}
                }
            } finally {
                updateUiState { copy(isLoading = false) }
            }
        }
    }

    /** Fav & unFave */
    private fun getFavFromDb() {
        val serial = uiState.value.serial ?: return
        viewModelScope.launch {
            if (isFavUseCase(serial.postId)) updateUiState { copy(isFave = true) }
            else updateUiState { copy(isFave = false) }
        }
    }

    private fun switchFavStatus() {
        if (uiState.value.isFave) removeFromFavourites()
        else addToFavourites()
    }

    private fun addToFavourites() {
        val serial = uiState.value.serial ?: return
        updateUiState { copy(isFave = true) }
        sendFavoriteAddedEvent(serial.title, serial.type.name.lowercase())
        emitSideEffect(SingleSerialContract.Effect.ShowMessage(UiText.StringResource(R.string.video_added_to_favourite)))
        reactionScope.launch {
            try {
                addToFavoritesUseCase(serial.entityId, serial.postId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    private fun removeFromFavourites() {
        val serial = uiState.value.serial ?: return
        updateUiState { copy(isFave = false) }
        sendRemoveFavoriteEvent(serial.title, serial.type.name.lowercase())
        emitSideEffect(SingleSerialContract.Effect.ShowMessage(UiText.StringResource(R.string.video_remove_from_favourite)))
        reactionScope.launch {
            try {
                removeFromFavoritesUseCase(serial.entityId, serial.postId)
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
                val serial = uiState.value.serial ?: return@launch
                if (uiState.value.isDownloadedVideo) {
                    emitSideEffect(SingleSerialContract.Effect.NavigateToOfflinePlayer(serial))
                    return@launch
                }

                when (val result = userCanWatchUseCase(serial.entityId, BuildConfig.FLAVOR)) {
                    is Result.Success -> {
                        if (result.data) {
                            emitSideEffect(SingleSerialContract.Effect.NavigateToOnlinePlayer(serial.entityId))
                            return@launch
                        }
                        emitSideEffect(SingleSerialContract.Effect.ShowError(UiText.StringResource(R.string.single_activity_need_subscription)))
                    }

                    is Result.Error -> {
                        emitSideEffect(SingleSerialContract.Effect.ShowError(result.error.toUiText()))
                        when (result.error) {
                            Error.AccessDenied -> emitSideEffect(
                                SingleSerialContract.Effect.ShowError(
                                    UiText.StringResource(
                                        R.string.single_activity_need_subscription
                                    )
                                )
                            )

                            Error.NotLoggedIn -> updateUiState { copy(showLoginDialog = true) }

                            else -> updateUiState { copy(needTryAgainToWatch = true) }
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
        val serial = uiState.value.serial ?: return
        viewModelScope.launch {
            if (uiState.value.isDownloadRequestLoading) return@launch
            updateUiState { copy(isDownloadRequestLoading = true) }
            try {
                when (val result = downloadRequestUseCase(serial.entityId, BuildConfig.FLAVOR)) {
                    is Result.Success -> {
                        if (result.data) {
                            updateUiState { copy(needDownloadConformation = true) }
                        }
                    }

                    is Result.Error -> {
                        when (result.error) {
                            Error.AccessDenied -> updateUiState { copy(needDownloadPremiumService = true) }

                            else -> handleError(result.error)
                        }
                    }
                }
            } finally {
                updateUiState { copy(isDownloadRequestLoading = false) }
            }
        }
    }

    private fun observeDownloads() {
        val serial = uiState.value.serial ?: return
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                val download =
                    downloads.firstOrNull { it.toVideoUiModel().entityId == serial.entityId }
                updateUiState {
                    copy(videoDownloadState = download?.let {
                        toVideoDownloadState(it.toDownloadUiModel().downloadState)
                    } ?: SingleSerialContract.VideoDownloadState.NotExist)
                }
            }
        }
    }

    private fun toVideoDownloadState(download: DownloadStateUiModel?): SingleSerialContract.VideoDownloadState {
        return when (download) {
            DownloadStateUiModel.DOWNLOAD_COMPLETED -> SingleSerialContract.VideoDownloadState.Completed
            DownloadStateUiModel.IS_DOWNLOADING -> SingleSerialContract.VideoDownloadState.IsDownloading
            DownloadStateUiModel.IS_PAUSED -> SingleSerialContract.VideoDownloadState.Paused
            else -> SingleSerialContract.VideoDownloadState.Paused
        }
    }

    private suspend fun startDownload() {
        if (uiState.value.isDownloadRequestLoading) return
        val serial = uiState.value.serial ?: return
        updateUiState { copy(isDownloadRequestLoading = true) }
        try {
            updateUiState {
                copy(videoDownloadState = SingleSerialContract.VideoDownloadState.IsDownloading)
            }
            emitSideEffect(
                SingleSerialContract.Effect.ShowMessage(
                    UiText.StringResource(R.string.single_download_is_started)
                )
            )
            val handshakeSuccess = startDownloadUseCase(
                videoModel = serial.toDomain(),
                downloadUrl = RuntimeConfig.env.videoBaseUrl + serial.videoHash,
                flavor = BuildConfig.FLAVOR,
            )
            if (!handshakeSuccess) return
            emitSideEffect(SingleSerialContract.Effect.NavigateToDownload)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        } finally {
            updateUiState { copy(isDownloadRequestLoading = false) }
        }
    }

    private fun resumeDownload() {
        val serialId = uiState.value.serial?.entityId ?: return
        resumeDownloadUseCase(serialId, BuildConfig.FLAVOR)
    }

    private fun pauseDownload() {
        val serialId = uiState.value.serial?.entityId ?: return
        pauseDownloadUseCase(serialId)
    }

    private fun handleClickOnDownloadButton() {
        if (uiState.value.isDownloadRequestLoading) return
        if (uiState.value.isDownloadedVideo) {
            emitSideEffect(SingleSerialContract.Effect.ShowMessage(UiText.StringResource(R.string.activity_single_already_download)))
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
        updateUiState { copy(serialId = entityId?.toLong()) }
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
            uiState.value.serial?.let { getVideoData() }
            emitSideEffect(SingleSerialContract.Effect.ShowMessage(UiText.StringResource(R.string.subscription_plan_activated)))
        } else {
            emitSideEffect(SingleSerialContract.Effect.ShowMessage(UiText.StringResource(R.string.subscription_plan_canceled)))
        }
    }

    /** error handling */
    fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired) updateUiState {
            copy(
                showLoginDialog = true
            )
        }
        else emitSideEffect(SingleSerialContract.Effect.ShowError(error.toUiText()))
    }

    /** send events */
    private fun sendVideoDetailViewEvent(
        contentTitle: String, contentType: String, source: SourceScreens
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
