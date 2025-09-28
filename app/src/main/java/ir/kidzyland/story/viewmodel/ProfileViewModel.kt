package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.AuthRepositoryUseCase
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.UiState
import ir.kidzyland.story.view.utils.extension.toEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import toDomain
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases,
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    var profile: UserModel? = null
    val name: MutableLiveData<String?> = MutableLiveData()
    val avatar: MutableLiveData<String?> = MutableLiveData()

    val emptyNameError: MutableLiveData<Boolean> = MutableLiveData()
    val zeroAgeError: MutableLiveData<Boolean> = MutableLiveData()

    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val closeProfileActivity: MutableLiveData<Boolean> = MutableLiveData()
    val profileNoDataViewStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()


    var authorizedChildrenList: MutableLiveData<List<UserModel>> = MutableLiveData()
    var childrenIsLoading = MutableLiveData<Boolean>()
    val userSwitched: MutableLiveData<Boolean> = MutableLiveData()


    private var deviceId: String? = null

    enum class ProfileState { LOADING, NOT_LOGIN, CHILD_LOGIN, PARENT_LOGIN, NOT_LOADING }

    /**
     * favourites
     */
    private val _favouritesState =
        MutableStateFlow<UiState<List<StoryModel>>>(UiState.NotLoading)
    val favouritesState: StateFlow<UiState<List<StoryModel>>> =
        _favouritesState.asStateFlow()
    val storyModelUnFaved: MutableLiveData<StoryModel> = MutableLiveData()


    /**
     * downloads
     */
    private val _downloadsState =
        MutableStateFlow<UiState<List<StoryModel>>>(UiState.NotLoading)
    val downloadsState: StateFlow<UiState<List<StoryModel>>> =
        _downloadsState.asStateFlow()
    var downloadLinkLiveData: MutableLiveData<String?> = MutableLiveData()


    val pageState: MutableLiveData<ProfileState> = MutableLiveData()
    private fun setPageState(profileState: ProfileState) {
        pageState.value = profileState
    }


    init {
        getChildProfile()
        zeroAgeError.value = false
        emptyNameError.value = false

        getFirebaseToken()

    }

    fun getUserPhoneNumber() = profile?.phoneNumber

    fun getChildProfile() {
        profileRepositoryUseCase.getUserProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    profile = result.data.toPresentation()
                    handlePageStateBaseOnProfileData(result.data.toPresentation())
                    getStoriesOfUser()
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        setPageState(ProfileState.NOT_LOGIN)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun handlePageStateBaseOnProfileData(userModel: UserModel) {
        if (userModel.isParentLoggedIn()) {
            setPageState(ProfileState.PARENT_LOGIN)
        }
        if (userModel.isChildLoggedIn())
            setPageState(ProfileState.CHILD_LOGIN)
    }

    fun getUserName(): String? = profile?.name

    fun getUserAge(): Int = profile?.age ?: 0

    fun getUserAvatar(): String? = profile?.avatar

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
                authRepositoryUseCase.getAuthorizedChildren(isLoginProcess = false)
                    .also { childrenIsLoading.value = false }) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        //there is not authorized children
                        authorizedChildrenList.value = emptyList<UserModel>()
                    } else {
                        //check is child logged in or not, if not , must login with first child
                        authorizedChildrenList.value = result.data.map { dependentUser ->
                            dependentUser.toPresentation()
                        }.toMutableList()
                    }
                }

                is Result.Error -> {
                    stopLoading()
                    when (result.error) {
                        Error.NotLoggedIn -> {
                            setPageState(ProfileState.NOT_LOGIN)
                        }

                        else -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }

                else -> {}
            }
        }
    }

    fun switchAuthorizedChild(ssoId: Long) {
        setPageState(ProfileState.LOADING)
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.switchAuthorizedChild(ssoId, deviceId ?: "").also {
                    setPageState(ProfileState.NOT_LOADING)
                }) {
                is Result.Success -> {
                    setPageState(ProfileState.CHILD_LOGIN)
                    delay(100)
                    getChildProfile()
                    childSwitchedSuccessfulEvent()
                    userSwitched.value = true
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

    fun getStoriesOfUser() {
        getFavouriteStories()
        getDownloadedStories()
    }

    /**
     * favourites
     */

    fun getFavouriteStories() {

        _favouritesState.value = UiState.Loading
        viewModelScope.launch {
            when (val response = favouriteRepositoryUseCases.getFavourites()
                .also { _favouritesState.value = UiState.NotLoading }) {
                is Result.Success -> {
                    _favouritesState.value =
                        UiState.Data(response.data.map { it.toPresentation() }.toMutableList())
                }

                is Result.Error -> {
                    _favouritesState.value = UiState.Error(response.error)
                }
            }
        }
    }

    fun unFaveStory(story: StoryModel) {
        if (_favouritesState.value.isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.be_patient)
            return
        }

        _favouritesState.value = UiState.Loading
        viewModelScope.launch {
            when (
                val result =
                    favouriteRepositoryUseCases.unFavPost(story.id)
                        .also { _favouritesState.value = UiState.NotLoading }) {
                is Result.Success -> {
                    storyModelUnFaved.value = story
                    messageEvent.value =
                        MessageEvent(
                            textRes = R.string.story_details_remove_from_favourites,
                            iconRes = R.drawable.ic_fav
                        )
                    favouriteRepositoryUseCases.deleteFav(story.id)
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
    private fun getDownloadedStories() {

        _downloadsState.value = UiState.Loading
        storyRepositoryUseCase.invoke().onEach { list ->
            _downloadsState.value = UiState.Data(list.map {
                it.toPresentation()
            }.toMutableList())
        }.launchIn(viewModelScope)
    }

    suspend fun deleteDownloadedStory(story: StoryModel): Boolean {
        if (storyRepositoryUseCase.deleteDownloadedStory(story.toDomain())) {
            MainViewModel.isDownloadTableChanged = true
            story.persianName?.let { deleteDownloadedStoryEvent(story.entityId, it) }
            resetDownloadedData()
            return true
        }
        return false
    }

    fun resetDownloadedData() {
        getDownloadedStories()
    }

    fun registerStory(entityId: Long) {
        viewModelScope.launch {

            when (val result = storyRepositoryUseCase.getDownloadLink(entityId)) {
                is Result.Success -> {

                    result.data.let { streamItem ->
                        if (TextUtils.isEmpty(streamItem.link)) {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.download_story_error))
                            return@launch
                        }
                        downloadLinkLiveData.value = streamItem.link
                    }
                }

                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                        }

                        Error.Internet -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
                        }

                        else -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.download_story_error))
                        }
                    }
                }
            }
        }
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
            when (val result = profileRepositoryUseCase.logout()) {
                is Result.Success -> {
                    favouriteRepositoryUseCases.deleteAllFav()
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
        profileRepositoryUseCase.setNightMode(NightMode.AUTO.name)
    }
}