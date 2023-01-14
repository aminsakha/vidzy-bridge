package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class DownloadVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : ViewModel() {

    val videos: MutableLiveData<List<Video>> = MutableLiveData()

    var downloadPause: MutableLiveData<Boolean> = MutableLiveData()

    var downloadingAdapterPosition: Int? = null

    var downloadingModel: MutableLiveData<Map<String, Int>> = MutableLiveData()


    init {
        videos.value = arrayListOf()
        getDownloadVideos()
    }

    private fun getDownloadVideos() = videoRepositoryUseCase.invoke().onEach {
        videos.value = it
    }.launchIn(viewModelScope)


    override fun onCleared() {
        super.onCleared()
    }

    fun removeVideo(video: Video) {
        viewModelScope.launch {
            val result = videoRepositoryUseCase.removeVideo(video)
        }
    }

}