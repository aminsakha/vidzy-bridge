package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FreeVideosViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var videosPageNum = 1
    private var hasMoreVideos = true


    init {
        resetData()
    }


    private fun resetData() {
        videos.value = arrayListOf()
        videosUpdated.value = arrayListOf()
        noVideosFound.value = false
        videosPageNum = 1
        hasMoreVideos = true

        getFreeVideos()
    }


    fun getFreeVideos() {
        if (isLoading() || !hasMoreVideos)
            return

        startLoading()
        viewModelScope.launch {
            when (val response = videoRepositoryUseCase.getFreeVideos(page = videosPageNum)
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        handleNoVideos()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        videos.value?.addAll(result)
                        videosUpdated.value = result.toMutableList()
                        videosPageNum += 1
                    }
                }
                is Result.Error -> handleNoVideos(response.error)

            }
        }
    }

    fun enterFreeVideosActivity() {
        eventManager.enterFreeVideosActivity()
    }

    private fun handleNoVideos(error: Error? = null) {
        if (videosPageNum == 1) {
            noVideosFound.value = true
            videoEmptyState.postValue(
                when (error) {
                    is Error.Internet -> EmptyStateCause.Internet
                    else -> EmptyStateCause.Server
                }
            )
        } else {
            error?.let { handleError(it) }
            hasMoreVideos = false
        }
    }

}