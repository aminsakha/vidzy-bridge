package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import com.tonyodev.fetch2.Fetch
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import javax.inject.Inject


@HiltViewModel
class DownloadVideoViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val videos: MutableLiveData<List<VideoModel>> = MutableLiveData()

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

    fun canDoDownloadActions(): Boolean {
        notLoggedIn.value = !profileRepositoryUseCase.isLoggedIn()
        if (notLoggedIn.value == true) return false
        if (userHasPremium() == false) return false
        return true
    }

    fun userHasPremium(): Boolean? {
        hasPremiumService.value =
            subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
        return hasPremiumService.value
    }


}