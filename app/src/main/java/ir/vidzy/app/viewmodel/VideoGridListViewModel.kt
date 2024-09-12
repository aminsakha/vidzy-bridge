package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.view.activity.GridVideoListActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.CharacterRepositoryUseCase
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoGridListViewModel @Inject constructor(
    private val characterRepositoryUseCase: CharacterRepositoryUseCase,
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    var characterName = ""


    var seasonName = ""
    var seasonId: Long? = null

    enum class ActivityType { CHARACTER_DATA, SEASON_DATA }

    var activityType: MutableLiveData<ActivityType> = MutableLiveData()

    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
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
        }
    }

    fun getVideoList() {
        if (isLoading() || !hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response = when (activityType.value) {

                ActivityType.CHARACTER_DATA -> {
                    characterRepositoryUseCase.getCharacterDataList(characterName, videosPageNum)
                }

                else -> {
                    serialRepositoryUseCase.getEpisodesOfSeason(seasonId!!)
                }

            }.also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                        videoEmptyState.value = EmptyStateCause.Data
                    } else {
                        if (isSeasonDataType()) hasMoreVideos = false
                        val result = response.data.map { it.toPresentation() }
                        videos.value?.addAll(result)
                        videosUpdated.value = result.toMutableList()
                        videosPageNum += 1
                    }
                }

                is Result.Error -> handleNoVideos(error = response.error)
            }
        }
    }

    private fun getAllSeasonsAndEpisodes() {
        if (isLoading())
            return
        seasonId?.let {
            startLoading()
            viewModelScope.launch {
                when (val response =
                    serialRepositoryUseCase.getEpisodesOfSeason(it)
                        .also { stopLoading() }) {
                    is Result.Success -> {
                        if (response.data.isNullOrEmpty()) {
                            if (videos.value.isNullOrEmpty())
                                videoEmptyState.postValue(EmptyStateCause.Data)
                        } else {
                            val result = response.data.map { it.toPresentation() }
                            videos.value?.addAll(result)
                            videosUpdated.value = result.toMutableList()
                            videosPageNum += 1
                        }
                    }

                    is Result.Error -> {
                        handleNoVideos(error = response.error)
                    }
                }
            }
        } ?: run {
            errorEvent.value = ErrorEvent("", R.string.season_there_is_problem)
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
                        EmptyStateCause.Data
                    )

                    else -> videoEmptyState.postValue(
                        EmptyStateCause.Server
                    )
                }
            } else {
                error?.let { handleError(it) }
                hasMoreVideos = false
            }
        }
    }


    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    fun sendEventToFirebase() {
        when (activityType.value) {

            ActivityType.CHARACTER_DATA -> {
                eventManager.enterCharacterDataActivity(characterName)
            }

            else -> {}
        }
    }

}