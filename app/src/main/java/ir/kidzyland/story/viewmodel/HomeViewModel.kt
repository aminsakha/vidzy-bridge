package ir.kidzyland.story.viewmodel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.domain.usecases.UpdateRepositoryUseCases
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.getCurrentTime
import ir.kidzyland.story.util.getDaySeconds
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    companion object {
        const val NEW_TAG = "New"
        var appStartTime: Long = 0
    }

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    var updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val categories: MutableLiveData<List<TagTreeModel>> = MutableLiveData()
    private val _categories: MutableList<TagTreeModel> = mutableListOf()


    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val nightMode: MutableLiveData<String> = MutableLiveData()

//    val showPopUp: MutableLiveData<Boolean> = MutableLiveData()
//    var selectedStory: StoryModel? = null

    val homeDataEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()


    fun isCategoriesLoaded() = !categories.value.isNullOrEmpty()

    init {
        sendOpenHomePageScreenTimeEvent(getCurrentTime())

        isMute.value = isMusicMute()
        categories.value = mutableListOf()
//        showPopUp.value = false

        appStartTime = System.currentTimeMillis()
    }

    fun getCategories() {
        startLoading()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getAllStoryDynamicTagTree().also {
                stopLoading()
            }) {
                is Result.Success -> {
                    if (result.data.isNotEmpty()) {
                        val items = result.data.map { it.toPresentation() }
                        _categories.addAll(items)
                        categories.value = _categories
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> homeDataEmptyStateCause.postValue(EmptyStateCause.Data)
                        is Error.Internet -> homeDataEmptyStateCause.postValue(EmptyStateCause.Internet)
                        else -> homeDataEmptyStateCause.postValue(EmptyStateCause.Server)
                    }
                }
            }
        }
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

    fun updateNightMode(startTime: String, endTime: String) {
        nightMode.value = if (profileRepositoryUseCase.getNightMode() == NightMode.AUTO.name) {
            val currentTimeSec = getDaySeconds(getCurrentTime())
            val startDaySec = getDaySeconds(startTime)
            val endDaySec = getDaySeconds(endTime)

            if (currentTimeSec < startDaySec || currentTimeSec > endDaySec) {
                NightMode.NIGHT.name
            } else {
                NightMode.DAY.name
            }
        } else {
            profileRepositoryUseCase.getNightMode()
        }
    }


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
        eventManager.clickOnMuteUnMuteButtonEvent()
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

    fun sendOpenStoryAsGuestEvent(entityId: Long, title: String) {
        eventManager.openStoryAsGuestEvent(entityId, title)
    }


    fun sendSearchFromHomePageEvent() {
        eventManager.searchFromHomePage()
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

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    enum class NightMode(mode: String) {
        DAY("day"),
        NIGHT("night"),
        AUTO("auto")
    }
}