package ir.vidzy.app.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {


    private val videos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val videosUpdated: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val noVideosFound: MutableLiveData<Boolean> = MutableLiveData()
    private var videosPageNum = 1
    private var hasMoreVideos = true
    private val itemsSize = 100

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
            when (val response = favouriteRepositoryUseCase.getFavourites(pageNum = videosPageNum , pageSize = itemsSize)
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreVideos = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        if (result.size < itemsSize)
                            hasMoreVideos = false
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

    fun sendClickOnVideo(title: String) {
        eventManager.clickOnVideo(title)
    }

    fun enterFavouriteActivity() {
        eventManager.enterFavouriteActivity()
    }
}