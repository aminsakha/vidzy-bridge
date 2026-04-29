package ir.kidzyland.story.viewmodel

import android.content.Context
import androidx.core.net.toUri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.auth.IsUserLoggedInUseCase
import ir.kidzyland.domain.usecases.base_info.CheckForUpdateUseCase
import ir.kidzyland.domain.usecases.favorite.DeleteAllFavoritesUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.profile.IsMusicMuteUseCase
import ir.kidzyland.domain.usecases.profile.LogOutUseCase
import ir.kidzyland.domain.usecases.profile.SetMusicMuteUseCasa
import ir.kidzyland.domain.usecases.profile.SetNightModeUseCase
import ir.kidzyland.domain.usecases.profile.UpdateUserProfileUseCase
import ir.kidzyland.domain.usecases.story.GetAllStoryCategoriesUseCase
import ir.kidzyland.domain.usecases.story.GetBannersUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.model.BannerUiModel
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.NightModeUiModel
import ir.kidzyland.story.model.UpdateInfoUiModel
import ir.kidzyland.story.model.profile.UserUiModel
import ir.kidzyland.story.model.profile.toPresentation
import ir.kidzyland.story.model.toPresentation
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.MusicManager
import ir.kidzyland.story.util.getCurrentTime
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
@Inject
constructor(
    private val getBannersUseCase: GetBannersUseCase,
    private val getAllStoryCategoriesUseCase: GetAllStoryCategoriesUseCase,
    private val isMusicMuteUseCase: IsMusicMuteUseCase,
    private val setMusicMuteUseCasaUseCase: SetMusicMuteUseCasa,
    private val logOutUseCase: LogOutUseCase,
    private val setNightModeUseCase: SetNightModeUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val checkForUpdateUseCase: CheckForUpdateUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val deleteAllFavoritesUseCase: DeleteAllFavoritesUseCase,
    private val isUserLoggedInUseCase: IsUserLoggedInUseCase,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserUiModel> = MutableLiveData()

    var updateReady: MutableLiveData<UpdateInfoUiModel> = MutableLiveData()
    val categories: MutableLiveData<List<CategoryUiModel>> = MutableLiveData()
    private val _categories: MutableList<CategoryUiModel> = mutableListOf()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    // It is false by default. It will be set to true when the app starts from the splash screen,
    // and then it will be set back to false after checking for authorized children on the home
    // page.
    var needToCheckAuthorizedChildren: Boolean = false
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val needForceLogout: MutableLiveData<Boolean> = MutableLiveData()

    val homeDataEmptyStateCause: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()
    val sliders: MutableLiveData<List<BannerUiModel>> = MutableLiveData()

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

    fun isUserLoggedIn() = isUserLoggedInUseCase()

    private fun updateProfile() {
        viewModelScope.launch {
            when (updateUserProfileUseCase()) {
                is Result.Success -> {}
                is Result.Error -> {}
            }
        }
    }

    suspend fun getSliders() {
        when (val result = getBannersUseCase()) {
            is Result.Success -> {
                sliders.value =
                    if (result.data.isEmpty()) {
                        mutableListOf()
                    } else {
                        result.data.map { it.toPresentation() }
                    }
            }

            is Result.Error -> {
                handleHomeError(result.error)
            }
        }
    }

    suspend fun getCategories() {
        when (val result = getAllStoryCategoriesUseCase()) {
            is Result.Success -> {
                if (result.data.isNotEmpty()) {
                    val items = result.data.map { it.toPresentation() }
                    _categories.clear()
                    _categories.addAll(items)
                    categories.value = _categories
                }
            }

            is Result.Error -> {
                handleHomeError(result.error)
            }
        }
    }

    private fun handleHomeError(error: Error) {
        val cause =
            when (error) {
                is Error.NotFound -> EmptyStateCauseUiModel.Data
                is Error.Internet -> EmptyStateCauseUiModel.Internet
                else -> EmptyStateCauseUiModel.Server
            }

        homeDataEmptyStateCause.postValue(cause)
        sendOpenHomePageErrorEvent()
    }

    fun loadHomeData() {
        if (isSlidersLoaded() && isCategoriesLoaded()) return

        startLoading()

        viewModelScope.launch {
            try {
                coroutineScope {
                    if (!isSlidersLoaded()) {
                        async { getSliders() }
                    }
                    if (!isCategoriesLoaded()) {
                        async { getCategories() }
                    }
                }
            } finally {
                stopLoading()
            }
        }
    }

    fun getSelectedSlider(position: Int): BannerUiModel? {
        sliders.value?.let {
            return it[position]
        }
        return null
    }

    fun mustCheckAuthorizedChildren() {
        needToCheckAuthorizedChildren = true
    }

    /** user profile */
    fun getProfile() {
        getUserProfileUseCase()
            .onEach { result ->
                if (result == null) return@onEach

                profileUpdated.value = result.toPresentation()
                if (
                    !result.isCached &&
                        profileUpdated.value?.isAuthorized == false &&
                        needToCheckAuthorizedChildren
                ) {
                    getAuthorizedChildren()
                }
            }
            .launchIn(viewModelScope)
    }

    private fun getAuthorizedChildren() {
        viewModelScope.launch {
            when (
                val response =
                    getAuthorizedChildrenUseCase().also { needToCheckAuthorizedChildren = false }
            ) {
                is Result.Success -> {
                    if (response.data.isNotEmpty()) {
                        needForceLogout.value = true
                    }
                }

                is Result.Error -> {}
            }
        }
    }

    /** start playing song */
    fun playMainIntroSong(context: Context) {
        if (MusicManager.getInstance().mediaPlayer == null)
            MusicManager.getInstance().play(context, R.raw.home_main_intro, true)
    }

    fun stopMainIntoSong() {
        MusicManager.getInstance().stopMusic()
    }

    /** toggle music mute-unMute */
    fun toggleMainIntro() {
        clickOnMuteUnMuteButtonEvent(isMute.value)
        isMute.value?.let { updateMusicSetting(!it) }
    }

    fun updateMusicSetting(mute: Boolean) {
        setMusicMute(mute)
        if (mute) MusicManager.getInstance().muteMusic()
        else MusicManager.getInstance().unMuteMusic()
    }

    private fun resetNightMode() {
        setNightModeUseCase(NightModeUiModel.AUTO.name)
    }

    /** Log out */
    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = checkForUpdateUseCase(BuildConfig.VERSION_CODE)) {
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

    fun logout() {
        loading.value = true
        viewModelScope.launch {
            when (val result = logOutUseCase()) {
                is Result.Success -> {
                    deleteAllFavoritesUseCase()
                    resetNightMode()
                    userLoggedOut.value = true
                }

                is Result.Error -> handleError(result.error)
            }
            loading.value = false
        }
    }

    /** send events */
    private fun sendOpenHomePageErrorEvent() {
        eventManager.openHomePageErrorEvent()
    }

    private fun sendOpenHomePageScreenTimeEvent(screenTime: String) {
        eventManager.openHomePageScreenTimeEvent(screenTime)
    }

    fun sendSearchFromHomePageEvent() {
        eventManager.searchFromHomePage()
    }

    private fun clickOnMuteUnMuteButtonEvent(isMute: Boolean?) {
        val muteState = if (isMute == true) "unMute" else "mute"
        eventManager.clickOnMuteUnMuteButtonEvent(muteState)
    }

    private fun setMusicMute(mute: Boolean) {
        isMute.value = mute
        setMusicMuteUseCasaUseCase(mute)
    }

    fun isMusicMute(): Boolean = isMusicMuteUseCase()

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    fun sendSelectCategoryEvent(categoryName: String) {
        sendEventUseCase(
            AppAnalyticsEvents.CategorySelect(
                categoryName = categoryName,
                sourceScreen = SourceScreens.HOME,
            )
        )
    }

    fun sendBannerClickedEvent(bannerInfo: String) {
        sendEventUseCase(
            AppAnalyticsEvents.BannerClick(
                bannerInfo = bannerInfo,
                sourceScreen = SourceScreens.HOME
            )
        )
    }

    fun sendNavigationItemClickedEvent(navItemName: AppAnalyticsEvents.NavigationItem) {
        sendEventUseCase(AppAnalyticsEvents.NavigationItemClick(navItemName))
    }

    fun sendUserChangedNightModeEvent(mode: String) {
        eventManager.userChangedNightMode(mode)
    }

    fun makeTagTreeModelFromUri(uri: String): CategoryUiModel? {
        val parts = uri.split("?")
        val categoryId = parts[0].toUri().lastPathSegment?.toLongOrNull()

        if (parts.size > 1) {
            val queryParams = parts[1].split("&")

            val title = queryParams[0].split("=").getOrNull(1)
            val imageHash = queryParams[1].split("=").getOrNull(1)
            return CategoryUiModel(
                id = categoryId ?: 0,
                categoryTitle = title,
                imageHash = imageHash,
            )
        }
        return null
    }
}
