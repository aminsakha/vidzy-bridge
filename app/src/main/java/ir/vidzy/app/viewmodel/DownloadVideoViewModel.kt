package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.checkconnectivity.CheckConnectivityModule
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class DownloadVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase
) : ViewModel() {

    val videos: MutableLiveData<List<Video>> = MutableLiveData()

    var downloadingModel: MutableLiveData<Map<String, Int>> = MutableLiveData()

    val isInternetConnected: MutableLiveData<Boolean> = MutableLiveData()

    lateinit var checkingInternetJob: Job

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

    fun checkLoggedInStatus() = profileRepositoryUseCase.isLoggedIn()

    fun startCheckInternetTimer() {
        checkingInternetJob = CoroutineScope(Dispatchers.IO).launchPeriodicAsync(1000) {
            val connectionState: CheckConnectivityModule.ConnectivityState =
                CheckConnectivityModule.checkHasConnectionAndInternet()
            if (connectionState == CheckConnectivityModule.ConnectivityState.HASINTERNET) {
                isInternetConnected.postValue(true)
                checkingInternetJob.cancel()
            } else
                isInternetConnected.postValue(false)
        }
    }

    private fun CoroutineScope.launchPeriodicAsync(
        repeatMillis: Long,
        action: () -> Unit
    ) = this.async {
        if (repeatMillis > 0) {
            while (isActive) {
                action()
                delay(repeatMillis)
            }
        } else {
            action()
        }
    }

}