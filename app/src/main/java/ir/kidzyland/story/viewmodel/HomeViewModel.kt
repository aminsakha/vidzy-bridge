package ir.kidzyland.story.viewmodel

import android.content.Context
import androidx.core.net.toUri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.domain.usecases.UpdateRepositoryUseCases
import ir.kidzyland.domain.usecases.UpdateUserProfileUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.BannerModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.getCurrentTime
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases,
    private val eventManager: EventManager,
) :
    BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    var updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val categories: MutableLiveData<List<TagTreeModel>> = MutableLiveData()
    private val _categories: MutableList<TagTreeModel> = mutableListOf()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    // It is false by default. It will be set to true when the app starts from the splash screen,
    // and then it will be set back to false after checking for authorized children on the home page.
    var needToCheckAuthorizedChildren: Boolean = false
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val needForceLogout: MutableLiveData<Boolean> = MutableLiveData()


    val homeDataEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val sliders: MutableLiveData<List<BannerModel>> = MutableLiveData()

    fun isSlidersLoaded() = sliders.value != null
    fun isCategoriesLoaded() = !categories.value.isNullOrEmpty()

    init {
        updateProfile()
        sendOpenHomePageScreenTimeEvent(getCurrentTime())
        isMute.value = isMusicMute()
        categories.value = mutableListOf()
        eventManager.sendFromEnterToFirstPlaySession()

        notLoggedIn.value = !isUserLoggedIn()
    }

    fun isUserLoggedIn() = profileRepositoryUseCase.isLoggedIn()

    private fun updateProfile() {
        viewModelScope.launch {
            when (updateUserProfileUseCase()) {
                is Result.Success -> {}
                is Result.Error -> {}
            }
        }
    }

    fun getSliders() {
        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    storyRepositoryUseCase.getBanners().also { stopLoading() }
            ) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        sliders.value = mutableListOf()
                    } else {
                        sliders.value = result.data.map { it.toPresentation() }
                    }

                    getCategories()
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

    fun getSelectedSlider(position: Int): BannerModel? {
        sliders.value?.let {
            return it[position]
        }
        return null
    }

    fun mustCheckAuthorizedChildren() {
        needToCheckAuthorizedChildren = true
    }

    fun getCategories() {
        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    storyRepositoryUseCase.getAllStoryDynamicTagTree().also { stopLoading() }
            ) {
                is Result.Success -> {
                    if (result.data.isNotEmpty()) {
                        val items = result.data.map { it.toPresentation() }
                        _categories.clear()
                        _categories.addAll(items)
                        categories.value = _categories
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.NotFound -> {
                            homeDataEmptyStateCause.postValue(EmptyStateCause.Data)
                            sendOpenHomePageErrorEvent()
                        }

                        is Error.Internet -> {
                            homeDataEmptyStateCause.postValue(EmptyStateCause.Internet)
                        }

                        else -> {
                            homeDataEmptyStateCause.postValue(EmptyStateCause.Server)
                            sendOpenHomePageErrorEvent()
                        }
                    }
                }
            }
        }
    }

    /**
     * user profile
     */

    fun getProfile() {
        getUserProfileUseCase().onEach { result ->
            if (result == null) return@onEach

            profileUpdated.value = result.toPresentation()
            if (!result.isCached && profileUpdated.value?.isAuthorized == false && needToCheckAuthorizedChildren) {
                getAuthorizedChildren()
            }
        }.launchIn(viewModelScope)
    }

    private fun getAuthorizedChildren() {
        viewModelScope.launch {
            when (val response = getAuthorizedChildrenUseCase().also {
                needToCheckAuthorizedChildren = false
            }) {
                is Result.Success -> {
                    if (response.data.isNotEmpty()) {
                        needForceLogout.value = true
                    }
                }

                is Result.Error -> {
                    //do nothing
                }
            }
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
        clickOnMuteUnMuteButtonEvent(isMute.value)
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

    private fun resetNightMode() {
        profileRepositoryUseCase.setNightMode(NightMode.AUTO.name)
    }

    /**
     * Log out
     */
    fun logout() {

        loading.value = true
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.logout()) {
                is Result.Success -> {
                    favouriteRepositoryUseCases.deleteAllFav()
                    resetNightMode()
                    userLoggedOut.value = true
                }

                is Result.Error -> handleError(result.error)
            }
            loading.value = false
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


    private fun clickOnMuteUnMuteButtonEvent(isMute: Boolean?) {
        val muteState = if (isMute == true) "unMute" else "mute"
        eventManager.clickOnMuteUnMuteButtonEvent(muteState)
    }

    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = updateRepositoryUseCases.checkForUpdate(BuildConfig.VERSION_CODE)) {
                is Result.Success -> {
                    updateReady.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    if (result.error is Error.CheckedOnce) {
                        return@launch
                    }
                }
            }
        }
    }

    fun sendSearchFromHomePageEvent() {
        eventManager.searchFromHomePage()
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

    fun sendSelectCategoryEvent(category: String) {
        eventManager.selectCategoryEvent(category)
    }

    fun sendBannerClickedEvent(bannerLink: String) {
        eventManager.bannerClickedEvent(bannerLink)
    }

    fun sendUserChangedNightModeEvent(mode: String) {
        eventManager.userChangedNightMode(mode)
    }

    fun makeTagTreeModelFromUri(uri: String): TagTreeModel? {
        val parts = uri.split("?")
        val categoryId = parts[0].toUri().lastPathSegment?.toLongOrNull()

        if (parts.size > 1) {
            val queryParams = parts[1].split("&")

            val title = queryParams[0].split("=").getOrNull(1)
            val imageHash = queryParams[1].split("=").getOrNull(1)
            return TagTreeModel(
                tagTreeCode = categoryId ?: 0,
                categoryTitle = title,
                imageHash = imageHash,
            )
        }
        return null
    }
}
