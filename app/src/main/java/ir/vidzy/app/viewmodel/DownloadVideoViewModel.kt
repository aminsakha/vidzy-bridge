package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.tonyodev.fetch2.Fetch
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import javax.inject.Inject


@HiltViewModel
class DownloadVideoViewModel @Inject constructor(
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val videos: MutableLiveData<List<VideoUiModel>> = MutableLiveData()

    val isInternetConnected: MutableLiveData<Boolean> = MutableLiveData()
    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()


    /**
     * firebase events
     */
    fun getPageConnectionMode(): String {
        return isInternetConnected.value?.let {
            if (it) "online" else "offline"
        } ?: kotlin.run {
            "online"
        }
    }

    fun sendClickOnPlayDownloadedVideo(name: String) {
        eventManager.clickOnPlayDownloadedVideo(name, getPageConnectionMode())
    }

    fun sendClickOnRemoveDownloadedVideo(name: String) {
        eventManager.clickOnRemoveDownloadedVideo(name, getPageConnectionMode())
    }

    fun sendClickOnResumeDownloadingVideo(name: String) {
        eventManager.clickOnResumeDownloadedVideo(name, getPageConnectionMode())
    }

    fun sendClickOnPauseDownloadingVideo(name: String) {
        eventManager.clickOnPauseDownloadedVideo(name, getPageConnectionMode())
    }

    /**
     * all downloads
     */
    fun getAllDownloadsVideos(fetch: Fetch?) {
        fetch?.getDownloads { downloads ->
            Logger.d("newD", "download list is updated ")
            videos.value = downloads.map { item -> item.toPresentation() }
        }
    }

    fun userHasPremium(): Boolean? {
        hasPremiumService.value =
            getSubscriptionTimeEndsUseCase() - System.currentTimeMillis() > 0
        return hasPremiumService.value
    }

}
