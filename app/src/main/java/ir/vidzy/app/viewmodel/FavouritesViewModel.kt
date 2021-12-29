package ir.vidzy.app.viewmodel

import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch

class FavouritesViewModel @ViewModelInject constructor(
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent
) : BaseViewModel() {


    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    private var videosPageNum = 1
    private var hasMoreVideos = true

    init {
        resetData()
    }


    fun resetData() {
        videos.value = arrayListOf()
        videosUpdated.value = arrayListOf()
        noVideosFound.value = false
        videosPageNum = 1
        hasMoreVideos = true

        getFavouritesList()
    }

    fun getFavouritesList() {
        if (isLoading() || !hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response = favouriteRepositoryUseCase.getFavourites(pageNum = videosPageNum)
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        videos.value?.addAll(result)
                        videosUpdated.value = result.toMutableList()
                        videosPageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (videosPageNum == 1)
                                noVideosFound.value = true
                            else
                                hasMoreVideos = false

                        }
                        else -> handleError(response.error)
                    }
                }
            }
        }
    }


    fun sendClickOnVideo(title : String) {
        firebaseEvent.clickOnVideo(title)
        metricsEvent.clickOnVideo(title)
    }
}