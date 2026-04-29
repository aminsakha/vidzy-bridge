package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.model.EmptyStateCauseUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.view.activity.GridVideoListActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.character.GetCharacterDataListUseCase
import ir.vidzy.domain.usecase.serial.GetEpisodesOfSeasonUseCase
import ir.vidzy.domain.usecase.video.GetVideoListByTagUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoGridListViewModel @Inject constructor(
    private val getCharacterDataListUseCase: GetCharacterDataListUseCase,
    private val getEpisodesOfSeasonUseCase: GetEpisodesOfSeasonUseCase,
    private val getVideoListByTagUseCase: GetVideoListByTagUseCase,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase
) : BaseViewModel() {

    var characterName = ""


    var seasonName = ""
    var seasonId: Long? = null
    var tagList: List<String> = emptyList()

    enum class ActivityType { CHARACTER_DATA, SEASON_DATA, TAG_DATA }

    var activityType: MutableLiveData<ActivityType> = MutableLiveData()

    private val videos: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()
    private var videosPageNum = 1
    private var hasMoreVideos = true


    fun resetData() {
        videos.value = arrayListOf()
        videosUpdated.value = arrayListOf()
        videosPageNum = 1
        hasMoreVideos = true

        getVideoList()
    }

    fun isCharacterDataType() = activityType.value == ActivityType.CHARACTER_DATA

    fun isSeasonDataType() = activityType.value == ActivityType.SEASON_DATA

    fun setActivityType(activityType: String) {
        when (activityType) {

            GridVideoListActivity.CHARACTER_DATA_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.CHARACTER_DATA
            }

            GridVideoListActivity.SEASON_DATA_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.SEASON_DATA
            }

            GridVideoListActivity.TAG_DATA_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.TAG_DATA
            }
        }
    }

    fun getVideoList() {
        if (isLoading() || !hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            val response = when (activityType.value) {

                ActivityType.CHARACTER_DATA -> {
                    getCharacterDataListUseCase(characterName, videosPageNum)
                }

                ActivityType.SEASON_DATA -> {
                    getEpisodesOfSeasonUseCase(seasonId!!)
                }

                ActivityType.TAG_DATA -> {
                    if (tagList.isEmpty()) {
                        null
                    } else {
                        getVideoListByTagUseCase(tagList, videosPageNum)
                    }
                }

                else -> null

            }
            stopLoading()

            when (response) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                        videoEmptyState.value = EmptyStateCauseUiModel.Data
                    } else {
                        if (isSeasonDataType()) hasMoreVideos = false
                        val result = response.data.map { it.toPresentation() }
                        videos.value?.addAll(result)
                        videosUpdated.value = result.toMutableList()
                        videosPageNum += 1
                    }
                }

                is Result.Error -> handleNoVideos(error = response.error)
                null -> {
                    hasMoreVideos = false
                    videoEmptyState.value = EmptyStateCauseUiModel.Data
                }
            }
        }
    }

    private fun handleNoVideos(error: Error? = null) {

        if (error is Error.NotLoggedIn) {
            handleError(error)
        } else {
            if (videosPageNum == 1) {
                when (error) {
                    is Error.Internet -> {
                        setNoInternet()
                    }

                    is Error.NotFound -> videoEmptyState.postValue(
                        EmptyStateCauseUiModel.Data
                    )

                    else -> videoEmptyState.postValue(
                        EmptyStateCauseUiModel.Server
                    )
                }
            } else {
                error?.let { handleError(it) }
                hasMoreVideos = false
            }
        }
    }


    /**
     * Firebase Events
     */
    fun sendContentSeasonViewEvent(contentTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.ContentSeasonView(
                contentTitle = contentTitle, sourceScreen = SourceScreens.EPISODE_LIST
            )
        )
    }

    fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = SourceScreens.EPISODE_LIST
            )
        )
    }

    private fun sendOpenSeasonEpisodesEvent(title: String) {
        eventManager.openSeasonEvent(title)
    }

    fun enterCharacterDataActivity(characterName: String) {
        eventManager.enterCharacterDataActivity(characterName)
    }

    fun sendEventToFirebase() {
        when (activityType.value) {

            ActivityType.CHARACTER_DATA -> {
                enterCharacterDataActivity(characterName)
            }

            ActivityType.TAG_DATA -> {
                // no-op
            }

            else -> {
                sendOpenSeasonEpisodesEvent(seasonName)
            }
        }
    }

}
