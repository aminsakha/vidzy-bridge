package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2core.DownloadBlock
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.domain.usecases.favorite.DeleteAllFavoritesUseCase
import ir.kidzyland.domain.usecases.favorite.DeleteFavoriteUseCase
import ir.kidzyland.domain.usecases.favorite.GetFavoritesUseCases
import ir.kidzyland.domain.usecases.favorite.UnFavoritePostUseCase
import ir.kidzyland.domain.usecases.profile.LogOutUseCase
import ir.kidzyland.domain.usecases.profile.SetNightModeUseCase
import ir.kidzyland.story.R

import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.NightModeUiModel
import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.model.profile.UserUiModel
import ir.kidzyland.story.model.profile.toPresentation
import ir.kidzyland.story.model.toPresentation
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

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val logOutUseCase: LogOutUseCase,
    private val setNightModeUseCase: SetNightModeUseCase,
    private val loginAuthorizedChild: LoginAuthorizedChildUseCase,
    private val getFavoritesUseCases: GetFavoritesUseCases,
    private val unFavoritePostUseCase: UnFavoritePostUseCase,
    private val deleteFavoriteUseCase: DeleteFavoriteUseCase,
    private val deleteAllFavoritesUseCase: DeleteAllFavoritesUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val fetch: Fetch,
    private val eventManager: EventManager
) : BaseViewModel(), FetchListener {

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

    enum class ProfileState { LOADING, NOT_LOGIN, CHILD_LOGIN, PARENT_LOGIN, NOT_LOADING }

    /**
     * favourites
     */
    private val _favouritesState =
        MutableStateFlow<UiState<List<StoryUiModel>>>(UiState.NotLoading)
    val favouritesState: StateFlow<UiState<List<StoryUiModel>>> =
        _favouritesState.asStateFlow()
    val storyModelUnFaved: MutableLiveData<StoryUiModel> = MutableLiveData()


    /**
     * downloads
     */
    private val _downloadsState =
        MutableStateFlow<UiState<List<StoryUiModel>>>(UiState.NotLoading)
    val downloadsState: StateFlow<UiState<List<StoryUiModel>>> =
        _downloadsState.asStateFlow()

    val downloadingStory: MutableLiveData<Download> = MutableLiveData()


    val pageState: MutableLiveData<ProfileState> = MutableLiveData()
    private fun setPageState(profileState: ProfileState) {
        pageState.value = profileState
    }


    init {
        getChildProfile()
        zeroAgeError.value = false
        emptyNameError.value = false

        getFirebaseToken()

        fetch.addListener(this)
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
        if (userUiModel.isChildLoggedIn())
            setPageState(ProfileState.CHILD_LOGIN)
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
                task.result?.let {
                    deviceId = it
                }
            }
        }
    }

    /**
     *  switch account
     */

    fun getAuthorizedChildren() {
        if (childrenIsLoading.value == true)
            return

        childrenIsLoading.value = true
        viewModelScope.launch {
            when (val result =
                getAuthorizedChildrenUseCase().also { childrenIsLoading.value = false }) {
                is Result.Success -> {
                    //check is child logged in or not, if not , must login with first child
                    authorizedChildrenList.value = result.data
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
            when (val result =
                loginAuthorizedChild(ssoId, deviceId ?: "").also {
                    setPageState(ProfileState.NOT_LOADING)
                }) {
                is Result.Success -> {
                    setPageState(ProfileState.CHILD_LOGIN)
                    delay(100)
                    getChildProfile()
                    childSwitchedSuccessfulEvent()
                    userSwitched.value = true
                    authorizedChildrenHolderIsClosed.value = true
                }

                is Result.Error -> {
                    errorEvent.postValue(result.error.toEvent())
                }
            }
        }
    }

    /**
     * user data
     */

    private fun getStoriesOfUser() {
        getFavouriteStories()
        getDownloadedStories()
    }

    /**
     * favourites
     */

    fun getFavouriteStories() {

        _favouritesState.value = UiState.Loading
        viewModelScope.launch {
            when (val response = getFavoritesUseCases()
                .also { _favouritesState.value = UiState.NotLoading }) {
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
                    unFavoritePostUseCase(story.id)
                        .also { _favouritesState.value = UiState.NotLoading }) {
                is Result.Success -> {
                    storyModelUnFaved.value = story
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_remove_from_favourites,
                            iconRes = R.drawable.ic_fav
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


    /**
     * downloads
     */
    fun refreshDownloadedStories() {
        getDownloadedStories()
    }

    private fun getDownloadedStories() {
        viewModelScope.launch {
            _downloadsState.value = UiState.Loading
            try {
                fetch.getDownloads { downloads ->
                    _downloadsState.value = UiState.Data(downloads.map { it.toPresentation() })
                    _downloadsState.value = UiState.NotLoading
                }
            } catch (exception: Exception) {
                AppLog.e("$TAG -> getDownloadedStories failed: ${exception.message}")
                _downloadsState.value = UiState.Error(Error.Unknown)
                _downloadsState.value = UiState.NotLoading
            }
        }
    }

    fun deleteDownloadedStory(story: StoryUiModel) {
        val downloadId = story.downloadId ?: return
        deleteDownloadedStoryEvent(story.entityId, story.englishName ?: "")
        fetch.remove(downloadId)
        fetch.delete(downloadId)
        getDownloadedStories()
    }


    private fun deleteDownloadedStoryEvent(entityId: Long, title: String) {
        eventManager.deleteDownloadedStoryEvent(entityId, title)
    }


    /**
     * Log out
     */
    fun logout() {
        if (isLoading())
            return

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
            EventManager.DetailsPlace.DETAILS_ACTIVITY
        )
    }

    private fun resetNightMode() {
        setNightModeUseCase(NightModeUiModel.AUTO.name)
    }


    /**
     * fetch callbacks
     */
    override fun onAdded(download: Download) {
        AppLog.d("${TAG} =>> onAdded")
    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        AppLog.d("${TAG} =>> onQueued")
    }

    override fun onWaitingNetwork(download: Download) {
        AppLog.d("${TAG} =>> onWaitingNetwork")
    }

    override fun onCompleted(download: Download) {
        AppLog.d("${TAG} =>> onCompleted")
        getDownloadedStories()
    }

    override fun onError(
        download: Download,
        error: com.tonyodev.fetch2.Error,
        throwable: Throwable?
    ) {
        AppLog.d("${TAG} =>> onError")
        _downloadsState.value = UiState.Error(Error.Unknown)
        _downloadsState.value = UiState.NotLoading
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        AppLog.d("${TAG} =>> onDownloadBlockUpdated")
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        AppLog.d("${TAG} =>> onStarted")
        getDownloadedStories()
    }

    override fun onProgress(
        download: Download,
        etaInMilliSeconds: Long,
        downloadedBytesPerSecond: Long
    ) {
        AppLog.d("${TAG} =>> onProgress")
        downloadingStory.value = download
    }

    override fun onPaused(download: Download) {
        AppLog.d("${TAG} =>> onPaused")
        getDownloadedStories()
    }

    override fun onResumed(download: Download) {
        AppLog.d("${TAG} =>> onResumed")
    }

    override fun onCancelled(download: Download) {
        AppLog.d("${TAG} =>> onCancelled")
    }

    override fun onRemoved(download: Download) {
        AppLog.d("${TAG} =>> onRemoved")
    }

    override fun onDeleted(download: Download) {
        AppLog.d("${TAG} =>> onDeleted")
    }


    override fun onCleared() {
        fetch.removeListener(this)
        super.onCleared()
    }
}
