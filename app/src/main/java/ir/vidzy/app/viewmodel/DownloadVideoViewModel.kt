package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.checkconnectivity.CheckConnectivityModule
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.DownloadRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class DownloadVideoViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val downloadRepositoryUseCase: DownloadRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val videos: MutableLiveData<List<Video>> = MutableLiveData()

    var downloadingModel: MutableLiveData<Map<String, Int>> = MutableLiveData()

    val isInternetConnected: MutableLiveData<Boolean> = MutableLiveData()
    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()


    lateinit var checkingInternetJob: Job

    init {
        getDownloadVideos()
    }

    private fun getDownloadVideos() = downloadRepositoryUseCase.invoke().onEach {
        videos.value = it
    }.launchIn(viewModelScope)

    fun removeVideo(video: Video) {
        viewModelScope.launch {
            val result = downloadRepositoryUseCase.removeVideo(video)
        }
    }

    fun isLoggedIn() = profileRepositoryUseCase.isLoggedIn()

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

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data - System.currentTimeMillis() > 0
                }
                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }


    /**
     * firebase events
     */

    fun sendClickOnPlayDownloadedVideo(name: String, mode: String) {
        eventManager.clickOnPlayDownloadedVideo(name, mode)
    }

    fun sendClickOnRemoveDownloadedVideo(name: String, mode: String) {
        eventManager.clickOnRemoveDownloadedVideo(name, mode)
    }

    fun sendClickOnResumeDownloadingVideo(name: String, mode: String) {
        eventManager.clickOnResumeDownloadedVideo(name, mode)
    }

    fun sendClickOnPauseDownloadingVideo(name: String, mode: String) {
        eventManager.clickOnPauseDownloadedVideo(name, mode)
    }

}