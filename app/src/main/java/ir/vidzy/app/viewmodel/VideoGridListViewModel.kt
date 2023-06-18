package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.view.activity.GridVideoListActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.CharacterRepositoryUseCase
import ir.vidzy.domain.usecase.DownloadRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoGridListViewModel @Inject constructor(
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val characterRepositoryUseCase: CharacterRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val downloadRepositoryUseCase: DownloadRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    var characterName = ""

    private enum class ActivityType { FAVOURITE, FREE_VIDEOS, CHARACTER_DATA, DOWNLOADED_VIDEOS }

    private var activityType: MutableLiveData<ActivityType> = MutableLiveData()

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

    fun setActivityType(activityType: String) {
        when (activityType) {
            GridVideoListActivity.FAVOURITE_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.FAVOURITE
            }
            GridVideoListActivity.FREE_VIDEOS_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.FREE_VIDEOS
            }
            GridVideoListActivity.CHARACTER_DATA_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.CHARACTER_DATA
            }
            GridVideoListActivity.DOWNLOADED_VIDEOS_ACTIVITY_TYPE -> {
                this.activityType.value = ActivityType.DOWNLOADED_VIDEOS
            }
        }
    }

    fun getVideoList() {
        if (isLoading() || !hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response = when (activityType.value) {
                ActivityType.FAVOURITE -> {
                    favouriteRepositoryUseCase.getFavourites(pageNum = videosPageNum)
                }
                ActivityType.CHARACTER_DATA -> {
                    characterRepositoryUseCase.getCharacterDataList(characterName, videosPageNum)
                }
                ActivityType.DOWNLOADED_VIDEOS -> {
                    downloadRepositoryUseCase.getAllCachedVideo()
                }
                else -> {
                    videoRepositoryUseCase.getFreeVideos(page = videosPageNum)
                }
            }.also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                        videoEmptyState.value = EmptyStateCause.Data
                    } else {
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

    private fun handleNoVideos(error: Error? = null) {
        if (error is Error.NotLoggedIn && activityType.value == ActivityType.FAVOURITE) {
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
            ActivityType.FAVOURITE -> {
                eventManager.enterFavouriteActivity()
            }
            ActivityType.FREE_VIDEOS -> {
                eventManager.enterFreeVideosActivity()
            }
            ActivityType.CHARACTER_DATA -> {
                eventManager.enterCharacterDataActivity(characterName)
            }
        }
    }

}