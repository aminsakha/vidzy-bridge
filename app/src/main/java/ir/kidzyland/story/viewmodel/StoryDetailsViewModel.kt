@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.favorite.DeleteFavoriteUseCase
import ir.kidzyland.domain.usecases.favorite.FavoritePostUseCase
import ir.kidzyland.domain.usecases.favorite.SaveInFavoritesUseCase
import ir.kidzyland.domain.usecases.favorite.UnFavoritePostUseCase
import ir.kidzyland.domain.usecases.story.GetStoryUsecase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.model.story.toPresentation
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.util.downloader.getEntityId
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryDetailsViewModel
@Inject
constructor(
    private val getStoryUseCase: GetStoryUsecase,
    private val unFavoritePostUseCase: UnFavoritePostUseCase,
    private val deleteFavoriteUseCase: DeleteFavoriteUseCase,
    private val favoritePostUseCase: FavoritePostUseCase,
    private val saveInFavoritesUseCase: SaveInFavoritesUseCase,
    private val isUserLoggedInUseCase: IsUserLoggedInUseCase,
    private val downloadController: DownloadController,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    var storyStation: EventManager.StoryStationType = EventManager.StoryStationType.NOT_SET
    var submitted: Boolean = false
    val story: MutableLiveData<StoryUiModel> = MutableLiveData()
    val isFav: MutableLiveData<Boolean> = MutableLiveData()
    var storyId: Long? = null

    val storyIsReadyForPlaying: MutableLiveData<Boolean> = MutableLiveData()

    val isExistInPausedDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val isExistInDownloadingDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val needDownloadConformation: MutableLiveData<Boolean> = MutableLiveData()
    val storyDownloadState: MutableLiveData<StoryDownloadState> =
        MutableLiveData(StoryDownloadState.NotExist)
    val storyDetailsLoading: MutableLiveData<Boolean> = MutableLiveData(false)

    sealed class StoryDownloadState {
        object Completed : StoryDownloadState()

        object Paused : StoryDownloadState()

        object IsDownloading : StoryDownloadState()

        object NotExist : StoryDownloadState()

        fun isDownloaded(): Boolean = this is Completed

        fun isExistInPausedDownloadList(): Boolean = this is Paused

        fun isExistInDownloadingList(): Boolean = this is IsDownloading
    }

    fun getStoryModel() = story.value

    fun setStoryModel(storyModel: StoryUiModel) {
        story.value = storyModel
        storyId = storyModel.entityId
        sendStoryDetailsViewedEvent()
        checkStoryModelDownloadState()
    }

    init {
        observeDownloads()
    }

    private fun isUserLoggedIn() = isUserLoggedInUseCase()

    private fun isNotUserLoggedIn(): Boolean {
        notLoggedIn.value = isUserLoggedInUseCase().not()
        return notLoggedIn.value ?: true
    }

    fun getOneStory(entityId: Long) {
        viewModelScope.launch {
            getStoryUseCase(entityId).loadResult(isLoading = { storyDetailsLoading.value = it }) {
                val storyModel = it.data.toPresentation()
                story.value = storyModel
                sendStoryDetailsViewedEvent()
                checkStoryModelDownloadState()
                sendNeededEvents()
            }
        }
    }

    private fun sendNeededEvents() {
        sendOpenStoryByStationEvent(getStoryModel()?.persianName ?: "", storyStation)

        if (submitted) {
            sendOpenSubmittedStoryEvent(getStoryModel()?.persianName ?: "")
        }
    }

    private fun toggleFavoriteState() {
        getStoryModel()?.let { story ->
            if (!story.isFaved) favStory(story) else unFaveStory(story)
        }
    }

    private fun unFaveStory(story: StoryUiModel) {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val result = unFavoritePostUseCase(postId = story.id).also { stopLoading() }) {
                is Result.Success -> {
                    isFav.value = false
                    story.isFaved = false
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_remove_from_favourites,
                            iconRes = R.drawable.ic_fav,
                        )
                    deleteFavoriteUseCase(postId = story.id)
                    sendRemoveFavoriteEvent(story.persianName ?: story.englishName ?: "")
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    private fun favStory(story: StoryUiModel) {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val result = favoritePostUseCase(postId = story.id).also { stopLoading() }) {
                is Result.Success -> {
                    isFav.value = true
                    story.isFaved = true
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_add_to_favourites,
                            iconRes = R.drawable.ic_fav_star,
                        )
                    saveInFavoritesUseCase(postId = story.id)
                    sendFavoriteAddedEvent(
                        contentTitle = story.persianName ?: story.englishName ?: "",
                        categoryName = story.category ?: ""
                    )
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    /** send events */
    fun sendClickOnShare() {
        eventManager.clickOnShare(story.value?.persianName.toString(), story.value?.entityId!!)
    }

    fun sendGuestOpenLoginPageFromStoryEvent() {
        eventManager.guestOpenLoginPageFromStoryEvent(storyId ?: 0, story.value?.persianName ?: "")
    }

    fun sendOpenStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.openStoryByStationEvent(title, stationType)
    }

    fun sendOpenSubmittedStoryEvent(title: String) {
        eventManager.openSubmittedStoryEvent(title)
    }

    fun sendPlayStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.playStoryByStationEvent(title, stationType)
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    fun handleClickOnPlayStory() {
        if (isUserLoggedIn()) {
            val story = story.value ?: return

            story.submitted = submitted
            sendPlayStoryByStationEvent(story.persianName.toString(), storyStation)
            storyIsReadyForPlaying.value = true
        } else {
            sendGuestOpenLoginPageFromStoryEvent()
            notLoggedIn.value = true
        }

        if (submitted) {
            sendOpenSubmittedStoryEvent(story.value?.persianName ?: "")
        }
    }

    fun handleClickOnFavStory() {
        if (isUserLoggedIn()) {
            toggleFavoriteState()
        } else {
            notLoggedIn.value = true
        }
    }

    /** download */
    private fun isDownloadedStory() = storyDownloadState.value?.isDownloaded() ?: false

    private fun isExistInPausedDownloadList() =
        storyDownloadState.value?.isExistInPausedDownloadList() ?: false

    private fun isExistInDownloadingList() =
        storyDownloadState.value?.isExistInDownloadingList() ?: false

    private fun checkStoryModelDownloadState() {
        val entityId = getStoryModel()?.entityId ?: return
        viewModelScope.launch {
            val download = downloadController.getDownload(entityId)
            storyDownloadState.value =
                download?.let { toStoryDownloadState(it) } ?: StoryDownloadState.NotExist
        }
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                val entityId = getStoryModel()?.entityId ?: return@collect
                val download = downloads.firstOrNull { it.getEntityId() == entityId }
                storyDownloadState.value =
                    download?.let { toStoryDownloadState(it) } ?: StoryDownloadState.NotExist
            }
        }
    }

    private fun toStoryDownloadState(download: Download): StoryDownloadState {
        return when (download.state) {
            Download.STATE_COMPLETED -> StoryDownloadState.Completed
            Download.STATE_DOWNLOADING,
            Download.STATE_QUEUED,
            Download.STATE_RESTARTING -> StoryDownloadState.IsDownloading
            Download.STATE_STOPPED -> StoryDownloadState.Paused
            Download.STATE_FAILED -> StoryDownloadState.Paused
            else -> StoryDownloadState.Paused
        }
    }

    val navigateToProfile = MutableLiveData<Boolean>()
    private var isDownloadStarting = false

    fun handleClickOnDownloadButton() {
        if (isNotUserLoggedIn()) {
            return
        }

        if (isDownloadedStory()) {
            errorEvent.value = ErrorEvent(textRes = R.string.activity_single_already_download)
            return
        }

        if (isExistInPausedDownloadList()) {
            isExistInPausedDownloadList.value = true
            return
        }

        if (isExistInDownloadingList()) {
            isExistInDownloadingDownloadList.value = true
            return
        }

        needDownloadConformation.value = true
    }

    fun startDownload() {
        val storyModel = getStoryModel() ?: return
        viewModelScope.launch {
            if (isDownloadStarting) return@launch
            isDownloadStarting = true
            loading.value = true
            try {
                val handshakeSuccess = downloadController.startDownload(storyModel)
                if (!handshakeSuccess) {
                    loading.value = false
                    return@launch
                }
                loading.value = false
                navigateToProfile.value = false
                navigateToProfile.value = true
            } catch (_: Exception) {
                loading.value = false
            } finally {
                isDownloadStarting = false
            }
        }
    }

    fun resumeDownload() {
        val storyModel = getStoryModel() ?: return
        downloadController.resumeDownload(storyModel.entityId)
    }

    fun pauseDownload() {
        val storyModel = getStoryModel() ?: return
        downloadController.pauseDownload(storyModel.entityId)
    }

    fun onNavigateToProfileHandled() {
        navigateToProfile.value = false
    }

    /** events */
    private fun sendStoryDetailsViewedEvent() {
        sendEventUseCase(
            AppAnalyticsEvents.StoryDetailsView(
                contentTitle = story.value?.persianName ?: story.value?.englishName ?: "",
                sourceScreen = story.value?.category ?: "",
            )
        )
    }

    private fun sendFavoriteAddedEvent(contentTitle: String, categoryName: String) {
        sendEventUseCase(
            AppAnalyticsEvents.FavoriteAdd(
                contentTitle = contentTitle,
                categoryName = categoryName
            )
        )
    }

    private fun sendRemoveFavoriteEvent(contentTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.FavoriteRemove(
                contentTitle = contentTitle,
                sourceScreen = AppAnalyticsEvents.SourceScreens.DETAIL,
            )
        )
    }
}
