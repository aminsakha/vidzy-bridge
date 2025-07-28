package ir.kidzyland.story.viewmodel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.domain.usecases.UpdateRepositoryUseCases
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.StoryPosition
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.getCurrentTime
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    companion object {
        const val MIN_RAM_REQUIRED = 3200
        const val NEW_TAG = "New"
        var isDownloadTableChanged: Boolean = false
        var selectedStoryModel: StoryModel? = null
        var playingStoryType  = ""
        var nextStoryModel: StoryModel? = null

        var appStartTime: Long = 0
    }

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    val stories: MutableLiveData<List<StoryModel>> = MutableLiveData()
    val bgParentCreated: MutableLiveData<Boolean> = MutableLiveData()
    var updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()

    val positions: MutableList<StoryPosition> = mutableListOf()
    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val isFav: MutableLiveData<Boolean> = MutableLiveData()
    val showPopUp: MutableLiveData<Boolean> = MutableLiveData()
    var selectedStory: StoryModel? = null

    var runAnimateForFirstTime = true
    var touchScreenForFirstTime = false

    val homeDataEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()


    fun isStoriesLoaded() = !stories.value.isNullOrEmpty()

    init {
        sendOpenHomePageScreenTimeEvent(getCurrentTime())

        isMute.value = isMusicMute()
        stories.value = mutableListOf()
        showPopUp.value = false

        appStartTime = System.currentTimeMillis()
    }

    fun getProfile() {
        profileRepositoryUseCase.getProfile(true).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        notLoggedIn.value = true
                }
            }
        }.launchIn(viewModelScope)
    }

    fun getUserName(context: Context): String? = profileUpdated.value?.getDisplayName(context)

    fun getUserAge(): Int = profileUpdated.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = profileUpdated.value?.avatar


    fun getAllAudioStoriesOfMainPage() {
        if (isLoading())
            return

        homeDataEmptyStateCause.postValue(EmptyStateCause.None)
        startLoading()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getHomePageStories()) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        stories.value = result.data.map { it.toPresentation() }.sortedByDescending {
                            it.tags?.contains(NEW_TAG)
                        }
                    } else {
                        homeDataEmptyStateCause.postValue(EmptyStateCause.Data)
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.Internet -> {
                            homeDataEmptyStateCause.postValue(EmptyStateCause.Internet)
                        }

                        is Error.NotFound -> {
                            sendOpenHomePageErrorEvent()
                            homeDataEmptyStateCause.postValue(EmptyStateCause.Data)
                        }

                        else -> {
                            sendOpenHomePageErrorEvent()
                            homeDataEmptyStateCause.postValue(EmptyStateCause.Server)
                        }
                    }
                }
            }
            stopLoading()
        }
    }


    fun toggleFavoriteState(storyId: Long) {
        if (selectedStory?.isFaved == true)
            unFaveStory(storyId)
        else
            favStory(storyId)
    }

    private fun unFaveStory(storyId: Long) {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    favouriteRepositoryUseCases.unFavPost(storyId).also { stopLoading() }
            ) {
                is Result.Success -> {
                    isFav.value = false
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_remove_from_favourites,
                            iconRes = R.drawable.ic_fav
                        )
                    favouriteRepositoryUseCases.deleteFav(storyId)
                    selectedStory?.let {
                        sendRemoveFavoriteEvent(
                            selectedStory!!.entityId,
                            selectedStory!!.persianName
                        )
                    }
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }


    private fun favStory(storyId: Long) {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    favouriteRepositoryUseCases.favPost(storyId).also { stopLoading() }
            ) {
                is Result.Success -> {
                    isFav.value = true
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_add_to_favourites,
                            iconRes = R.drawable.ic_fav_star
                        )
                    favouriteRepositoryUseCases.insertFav(storyId)
                    selectedStory?.let {
                        sendAddToFavoriteEvent(
                            selectedStory!!.entityId,
                            selectedStory!!.persianName
                        )
                    }
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    fun getFavFromDb(postId: Long) {
        viewModelScope.launch {
            showPopUp.value = false
            when (val result = favouriteRepositoryUseCases.isFav(postId)) {
                true -> {
                    isFav.value = true
                    showPopUp.value = true
                }

                false -> {
                    isFav.value = false
                    showPopUp.value = true
                }
            }
        }
    }


    /**
     * handle payment
     */
    /*    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
            val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
            val paid = paymentUri?.getQueryParameter("paid")
            val isFree = paymentUri?.getQueryParameter("isFree")
            val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
            if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
                secondsLeft?.let { seconds ->
                    subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(seconds.toInt() * 1000L)
                    subscriptionTimeEnds = seconds.toLong()
                }
                subscriptionActivated.value = true
                messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
            } else
                messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
        }*/


    /**
     * start playing song
     */
    fun playMainIntro(context: Context) {
        viewModelScope.launch {
            if (MusicManager.getInstance().mediaPlayer == null) {
                MusicManager.getInstance().play(context, R.raw.home_main_intro, true)
                if (isMusicMute()) {
                    MusicManager.getInstance().muteMusic()
                }
            }
        }
    }

    fun stopMainInto() {
        MusicManager.getInstance().stopMusic()
    }

    /**
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        clickOnMuteUnMuteButtonEvent()
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
            setMusicMute(true)
        } else {
            MusicManager.getInstance().unMuteMusic()
            setMusicMute(false)
        }
    }

    fun updateMusicSettingWithPlayer() {
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
            isMute.value = true
        } else if (!isMusicMute()) {
            MusicManager.getInstance().unMuteMusic()
            isMute.value = false
        }
    }

    /**
     * send events
     */

    fun sendClickOnShare(entityId: Long, persianName: String) {
        eventManager.clickOnShare(persianName, entityId)
    }

    fun sendOpenStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.openStoryByStationEvent(title, stationType)
    }

    fun sendPlayStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.playStoryByStationEvent(title, stationType)
    }

    private fun sendOpenHomePageErrorEvent() {
        eventManager.openHomePageErrorEvent()
    }

    private fun sendOpenHomePageScreenTimeEvent(screenTime: String) {
        eventManager.openHomePageScreenTimeEvent(screenTime)
    }

    fun sendOpenLoginFromClickOnFavePagePage() {
        eventManager.openLoginFromClickOnFavePagePage()
    }

    fun openFavePage() {
        eventManager.openFavePage()
    }

    fun openDownloadPageEvent() {
        eventManager.openDownloadPageEvent()
    }

    private fun clickOnMuteUnMuteButtonEvent() {
        eventManager.clickOnMuteUnMuteButtonEvent("")
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = updateRepositoryUseCases.checkForUpdate(BuildConfig.VERSION_CODE)) {
                is Result.Success -> {
                    updateReady.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    if (result.error is Error.CheckedOnce)
                        return@launch
                }
            }
        }
    }

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        storyRepositoryUseCase.updateDownloadLimitCount(freeDownloadLimitCount)
    }

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        storyRepositoryUseCase.updateUserChangedSliderTimerCount(timerCount)
    }

    fun setStoryLimitCountForGuest(playLimitCount: Int) {
        profileRepositoryUseCase.setGuestPlayLimitCount(playLimitCount)
    }

    fun sendGuestOpenLoginPageFromStoryEvent(entityId: Long, title: String) {
        eventManager.guestOpenLoginPageFromStoryEvent(entityId, title)
    }

    fun sendOpenStoryAsGuestEvent(entityId: Long, title: String) {
        eventManager.openStoryAsGuestEvent(entityId, title)
    }

    fun sendOpenPlayerByNotificationEvent(storyName: String) {
        eventManager.openPlayerByNotification(storyName)
    }

    private fun setMusicMute(mute: Boolean) {
        isMute.value = mute
        profileRepositoryUseCase.setMusicMute(mute)
    }

    fun isMusicMute(): Boolean =
        profileRepositoryUseCase.isMusicMute()

    private fun sendAddToFavoriteEvent(entityId: Long, title: String?) {
        eventManager.addFavoriteStory(entityId, title, EventManager.DetailsPlace.MAIN_POP_UP)
    }

    private fun sendRemoveFavoriteEvent(entityId: Long, title: String?) {
        eventManager.removeFavoriteStory(entityId, title, EventManager.DetailsPlace.MAIN_POP_UP)
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}