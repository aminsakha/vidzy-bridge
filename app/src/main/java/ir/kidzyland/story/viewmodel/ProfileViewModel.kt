package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.annotation.OptIn
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.domain.usecases.favorite.DeleteAllFavoritesUseCase
import ir.kidzyland.domain.usecases.favorite.DeleteFavoriteUseCase
import ir.kidzyland.domain.usecases.favorite.GetFavoritesUseCases
import ir.kidzyland.domain.usecases.favorite.UnFavoritePostUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.profile.LogOutUseCase
import ir.kidzyland.domain.usecases.profile.SetNightModeUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.NightModeUiModel
import ir.kidzyland.story.model.profile.UserUiModel
import ir.kidzyland.story.model.profile.toPresentation
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.model.story.toPresentation
import ir.kidzyland.story.model.story.toStoryModel
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.UiState
import ir.kidzyland.story.view.utils.extension.toEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@UnstableApi
@HiltViewModel
class ProfileViewModel
@Inject
constructor(
    private val logOutUseCase: LogOutUseCase,
    private val setNightModeUseCase: SetNightModeUseCase,
    private val loginAuthorizedChild: LoginAuthorizedChildUseCase,
    private val getFavoritesUseCases: GetFavoritesUseCases,
    private val unFavoritePostUseCase: UnFavoritePostUseCase,
    private val deleteFavoriteUseCase: DeleteFavoriteUseCase,
    private val deleteAllFavoritesUseCase: DeleteAllFavoritesUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val downloadController: DownloadController,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    private val TAG = "ProfileViewModel"

    var profile: UserUiModel? = null
    val name: MutableLiveData<String?> = MutableLiveData()
    val avatar: MutableLiveData<String?> = MutableLiveData()

    val emptyNameError: MutableLiveData<Boolean> = MutableLiveData()
    val zeroAgeError: MutableLiveData<Boolean> = MutableLiveData()

    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val closeProfileActivity: MutableLiveData<Boolean> = MutableLiveData()
    val profileNoDataViewStateCause: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()

    var authorizedChildrenList: MutableLiveData<List<UserUiModel>> = MutableLiveData()
    var childrenIsLoading = MutableLiveData<Boolean>()
    var authorizedChildrenHolderIsClosed = MutableLiveData<Boolean>(true)
    val userSwitched: MutableLiveData<Boolean> = MutableLiveData()

    fun isChildrenHolderClose() = authorizedChildrenHolderIsClosed.value ?: true

    fun setChildrenHolderState(shouldClose: Boolean) {
        authorizedChildrenHolderIsClosed.value = shouldClose
    }

    private var deviceId: String? = null

    enum class ProfileState {
        LOADING,
        NOT_LOGIN,
        CHILD_LOGIN,
        PARENT_LOGIN,
        NOT_LOADING,
    }

    /** favourites */
    private val _favouritesState = MutableStateFlow<UiState<List<StoryUiModel>>>(UiState.NotLoading)
    val favouritesState: StateFlow<UiState<List<StoryUiModel>>> = _favouritesState.asStateFlow()
    val storyModelUnFaved: MutableLiveData<StoryUiModel> = MutableLiveData()

    /** downloads */
    private val _downloadsState = MutableStateFlow<UiState<List<StoryUiModel>>>(UiState.NotLoading)
    val downloadsState: StateFlow<UiState<List<StoryUiModel>>> = _downloadsState.asStateFlow()

    val downloadingStory: MutableLiveData<androidx.media3.exoplayer.offline.Download> =
        MutableLiveData()

    val pageState: MutableLiveData<ProfileState> = MutableLiveData()

    private fun setPageState(profileState: ProfileState) {
        pageState.value = profileState
    }

    init {
        getChildProfile()
        zeroAgeError.value = false
        emptyNameError.value = false

        getFirebaseToken()
        observeDownloads()
    }

    fun getUserPhoneNumber() = profile?.phoneNumber

    fun getChildProfile() {
        getUserProfileUseCase()
            .onStart { startLoading() }
            .onEach { result ->
                if (result == null) {
                    setPageState(ProfileState.NOT_LOGIN)
                    return@onEach
                }

                profile = result.toPresentation()
                handlePageStateBaseOnProfileData(result.toPresentation())
                getStoriesOfUser()
            }
            .onCompletion { stopLoading() }
            .launchIn(viewModelScope)
    }

    private fun handlePageStateBaseOnProfileData(userUiModel: UserUiModel) {
        if (userUiModel.isParentLoggedIn()) {
            setPageState(ProfileState.PARENT_LOGIN)
        }
        if (userUiModel.isChildLoggedIn()) setPageState(ProfileState.CHILD_LOGIN)
    }

    fun getUserName(): String? = profile?.name

    fun getUserAge(): Int = profile?.age ?: 0

    fun getUserAvatar(): String? = profile?.avatar

    fun getChildSsoId() = profile?.ssoId

    private fun isAgeOk(): Boolean {
        profile?.let {
            profile!!.age?.let {
                return (profile!!.age!! > 0)
            }
        }
        return false
    }

    fun authorizedChildrenListIsLoaded(): Boolean {
        return authorizedChildrenList.value?.isNotEmpty() == true
    }

    private fun isNameOk(): Boolean {
        profile?.let {
            return !TextUtils.isEmpty(profile!!.name)
        }
        return false
    }

    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let { deviceId = it }
            }
        }
    }

    /** switch account */
    fun getAuthorizedChildren() {
        if (childrenIsLoading.value == true) return

        childrenIsLoading.value = true
        viewModelScope.launch {
            when (
                val result = getAuthorizedChildrenUseCase().also { childrenIsLoading.value = false }
            ) {
                is Result.Success -> {
                    // check is child logged in or not, if not , must login with first child
                    authorizedChildrenList.value =
                        result.data
                            .map { dependentUser -> dependentUser.toPresentation() }
                            .toMutableList()

                    authorizedChildrenHolderIsClosed.value = false
                }

                is Result.Error -> {
                    stopLoading()
                    handleGetAuthorizedChildError(result.error)
                }
            }
        }
    }

    private fun handleGetAuthorizedChildError(error: Error) {
        when (error) {
            Error.NotLoggedIn -> {
                setPageState(ProfileState.NOT_LOGIN)
            }

            Error.EmptyResult -> {
                messageEvent.value =
                    MessageEvent(textRes = R.string.activity_profile_empty_authorized_child)
            }

            else -> {
                errorEvent.value = error.toEvent()
            }
        }
    }

    fun switchAuthorizedChild(ssoId: Long) {
        setPageState(ProfileState.LOADING)
        viewModelScope.launch {
            when (
                val result =
                    loginAuthorizedChild(ssoId, deviceId ?: "").also {
                        setPageState(ProfileState.NOT_LOADING)
                    }
            ) {
                is Result.Success -> {
                    setPageState(ProfileState.CHILD_LOGIN)
                    delay(100)
                    getChildProfile()
                    userSwitched.value = true
                    authorizedChildrenHolderIsClosed.value = true
                    sendSwitchProfileResultEvent(isSuccess = true)
                }

                is Result.Error -> {
                    sendSwitchProfileResultEvent(
                        isSuccess = false,
                        errorMessage = result.error.message ?: ""
                    )
                    errorEvent.postValue(result.error.toEvent())
                }
            }
        }
    }

    /** user data */
    private fun getStoriesOfUser() {
        getFavouriteStories()
        getDownloadedStories()
    }

    /** favourites */
    fun getFavouriteStories() {

        _favouritesState.value = UiState.Loading
        viewModelScope.launch {
            when (
                val response =
                    getFavoritesUseCases().also { _favouritesState.value = UiState.NotLoading }
            ) {
                is Result.Success -> {
                    _favouritesState.value =
                        UiState.Data(response.data.map { it.toPresentation() }.toMutableList())
                }

                is Result.Error -> {
                    _favouritesState.value = UiState.Error(response.error)
                }
            }
            stopLoading()
        }
    }

    fun unFaveStory(story: StoryUiModel) {
        if (_favouritesState.value.isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        _favouritesState.value = UiState.Loading
        viewModelScope.launch {
            when (
                val result =
                    unFavoritePostUseCase(story.id).also {
                        _favouritesState.value = UiState.NotLoading
                    }
            ) {
                is Result.Success -> {
                    storyModelUnFaved.value = story
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_remove_from_favourites,
                            iconRes = R.drawable.ic_fav,
                        )
                    deleteFavoriteUseCase(story.id)
                    sendRemoveFavoriteEvent(story.entityId, story.persianName)
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
        }
    }

    /** downloads */
    fun refreshDownloadedStories() {
        getDownloadedStories()
    }

    private fun getDownloadedStories() {
        viewModelScope.launch {
            _downloadsState.value = UiState.Loading
            try {
                val downloads = downloadController.loadDownloads()
                _downloadsState.value = UiState.Data(downloads.map { it.toStoryModel() })
                _downloadsState.value = UiState.NotLoading
            } catch (exception: Exception) {
                AppLog.e("$TAG -> getDownloadedStories failed: ${exception.message}")
                _downloadsState.value = UiState.Error(Error.Unknown)
                _downloadsState.value = UiState.NotLoading
            }
        }
    }

    fun deleteDownloadedStory(story: StoryUiModel) {
        sendDownloadRemovedEvent(
            contentTitle = story.persianName ?: story.englishName ?: "",
            categoryName = story.category ?: ""
        )
        downloadController.removeDownload(story.entityId)
    }

    fun pauseDownload(story: StoryUiModel) {
        downloadController.pauseDownload(story.entityId)
    }

    fun resumeDownload(story: StoryUiModel) {
        downloadController.resumeDownload(story.entityId)
    }

    /** Log out */
    fun logout() {
        if (isLoading()) return

        loading.value = true
        viewModelScope.launch {
            when (val result = logOutUseCase()) {
                is Result.Success -> {
                    deleteAllFavoritesUseCase()
                    resetNightMode()
                    userLoggedOut.value = true
                    sendLogOutEvent()
                }

                is Result.Error -> handleError(result.error)
            }
            loading.value = false
        }
    }

    /** Event */
    private fun sendSwitchProfileResultEvent(isSuccess: Boolean, errorMessage: String = "") {
        sendEventUseCase(
            AppAnalyticsEvents.ProfileSwitch(
                sourceScreen = AppAnalyticsEvents.SourceScreens.PROFILE,
                isSuccess = isSuccess,
                errorMessage = errorMessage
            )
        )
    }

    private fun sendDownloadRemovedEvent(contentTitle: String, categoryName: String) {
        sendEventUseCase(
            AppAnalyticsEvents.DownloadRemove(
                contentTitle = contentTitle,
                categoryName = categoryName
            )
        )
    }

    fun onSelectChildClick() {
        sendEventUseCase(AppAnalyticsEvents.SelectChild(AppAnalyticsEvents.SourceScreens.LOGIN))
    }

    fun clickOnSwitchAccountEvent() {
        eventManager.clickOnSwitchAccount()
    }

    fun childSwitchedSuccessfulEvent() {
        eventManager.childSwitchedSuccessful()
    }

    private fun sendLogOutEvent() {
        eventManager.logOut()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    private fun sendRemoveFavoriteEvent(entityId: Long, title: String?) {
        eventManager.removeFavoriteStory(
            entityId,
            title,
            EventManager.DetailsPlace.DETAILS_ACTIVITY,
        )
    }

    private fun resetNightMode() {
        setNightModeUseCase(NightModeUiModel.AUTO.name)
    }

    @OptIn(UnstableApi::class)
    private fun observeDownloads() {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                _downloadsState.value = UiState.Data(downloads.map { it.toStoryModel() })
                _downloadsState.value = UiState.NotLoading
                downloads
                    .firstOrNull {
                        it.state == androidx.media3.exoplayer.offline.Download.STATE_DOWNLOADING
                    }
                    ?.let { downloadingStory.value = it }
            }
        }

        viewModelScope.launch {
            downloadController.downloadUpdates.collect { download ->
                downloadingStory.value = download
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
    }
}
