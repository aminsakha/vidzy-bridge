package ir.vidzy.app.viewmodel

import UiState
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.R
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.app.model.PurchasedSubscriptionUiModel
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.authentication.LogoutUseCase
import ir.vidzy.domain.usecase.authentication.SwitchAuthorizedChildUseCase
import ir.vidzy.domain.usecase.favorite.GetFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import ir.vidzy.domain.usecase.general.GetSupportNumberUseCase
import ir.vidzy.domain.usecase.general.ReadMusicStateUseCase
import ir.vidzy.domain.usecase.general.SetMusicStateUseCase
import ir.vidzy.domain.usecase.profile.GetAuthorizedChildrenUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.domain.usecase.subscription.GetActiveSubscriptionUseCase
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class ProfileViewModel
@Inject
constructor(
    private val getSupportNumberUseCase: GetSupportNumberUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val switchAuthorizedChildUseCase: SwitchAuthorizedChildUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getActiveSubscriptionUseCase: GetActiveSubscriptionUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val readMusicStateUseCase: ReadMusicStateUseCase,
    private val setMusicStateUseCase: SetMusicStateUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    var loggedInChildProfile: MutableLiveData<UserUiModel> = MutableLiveData()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()

    // favourites
    val favouritesVideos: MutableLiveData<MutableList<Video>> = MutableLiveData()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    val remainTimerModel: MutableLiveData<FormattedTimeUiModel> = MutableLiveData()
    private val _subscriptionState =
        MutableLiveData<UiState<PurchasedSubscriptionUiModel>>(UiState.NotLoading)
    val subscriptionState: LiveData<UiState<PurchasedSubscriptionUiModel>> = _subscriptionState

    var authorizedChildrenList: List<UserUiModel> = emptyList()
    private val _childrenState = MutableStateFlow<UiState<List<UserUiModel>>>(UiState.NotLoading)
    val otherChildrenState: StateFlow<UiState<List<UserUiModel>>> = _childrenState.asStateFlow()

    val userSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    var userPhoneNumber: String = ""
        private set

    private var deviceId: String? = null

    enum class ProfileState {
        LOADING,
        NOT_LOGIN,
        CHILD_LOGIN,
        PARENT_LOGIN,
        NOT_LOADING,
    }

    val pageState: MutableLiveData<ProfileState> = MutableLiveData()

    private fun setPageState(profileState: ProfileState) {
        pageState.value = profileState
    }

    private var subscriptionTimerJob: Job? = null

    init {
        getFirebaseToken()
    }

    //    fun getParentPhoneNumber() = profileRepositoryUseCase.getSavedMobileNumber()

    fun getChildProfile() {
        // no need to update from remote because updated in home page
        getUserProfileUseCase()
            .onEach { result ->
                if (result == null) {
                    setPageState(ProfileState.NOT_LOGIN)
                    return@onEach
                }
                userPhoneNumber = result.phoneNumber ?: ""
                loggedInChildProfile.value = result.toPresentation()
                handlePageStateBaseOnProfileData(result.toPresentation())
                updateActiveSubscriptionStatus(result.isAuthorized)
            }
            .launchIn(viewModelScope)
    }

    private fun handlePageStateBaseOnProfileData(userUiModel: UserUiModel) {
        if (userUiModel.isParentLoggedIn()) {
            setPageState(ProfileState.PARENT_LOGIN)
        }
        if (userUiModel.isChildLoggedIn()) setPageState(ProfileState.CHILD_LOGIN)
    }

    fun getUserName(): String? = loggedInChildProfile.value?.name

    fun getUserAge(): Int = loggedInChildProfile.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = loggedInChildProfile.value?.avatar

    fun getChildSsoId() = loggedInChildProfile.value?.ssoId

    fun authorizedChildrenListIsLoaded() = authorizedChildrenList.size != 0

    // favourites
    fun getFavourites() {
        viewModelScope.launch {
            when (val result = getFavoritesUseCase(1, 3)) {
                is Result.Success -> {
                    val list = result.data
                    Logger.d("favourites", "getFavourites size is : ${list.size} ")
                    if (!list.isNullOrEmpty()) {
                        favouritesVideos.value = list.toMutableList()
                    } else {
                        favouritesVideos.value = arrayListOf()
                    }
                }

                is Result.Error -> {
                    if (result.error == Error.EmptyResult) favouritesVideos.value = arrayListOf()
                }
            }
        }
    }

    fun removeFromFavourites(video: Video) {
        viewModelScope.launch {
            startLoading()
            when (
                val result =
                    removeFromFavoritesUseCase(video.entityId, video.postId).also { stopLoading() }
            ) {
                is Result.Success -> {
                    sendRemoveFavoriteEvent(video.name, video.type.name.lowercase())
                    messageEvent.postValue(
                        MessageEvent(textRes = R.string.video_remove_from_favourite)
                    )
                    getFavourites()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    /** Log out */
    fun logout() {
        if (isLoading()) return

        loading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            when (
                val result =
                    logoutUseCase().also { withContext(Dispatchers.Main) { loading.value = false } }
            ) {
                is Result.Success -> {
                    withContext(Dispatchers.Main) { userLoggedOut.value = true }
                }

                is Result.Error -> withContext(Dispatchers.Main) { handleError(result.error) }
            }
        }
    }

    /** switch account */
    fun getAuthorizedChildren() {
        if (otherChildrenState.value.isLoading()) return

        _childrenState.value = UiState.Loading
        viewModelScope.launch {
            when (val result = getAuthorizedChildrenUseCase()) {
                is Result.Success -> {
                    _childrenState.value =
                        UiState.Data(
                            result.data
                                .map { dependentUser -> dependentUser.toPresentation() }
                                .filter { it.ssoId != getChildSsoId() }
                        )
                }

                is Result.Error -> _childrenState.value = UiState.Error(result.error)
            }
        }
    }

    fun switchAuthorizedChild(ssoId: Long) {
        setPageState(ProfileState.LOADING)
        viewModelScope.launch {
            when (
                val result =
                    switchAuthorizedChildUseCase(ssoId, deviceId).also {
                        setPageState(ProfileState.NOT_LOADING)
                    }
            ) {
                is Result.Success -> {
                    getChildProfile()
                    sendSwitchProfileEvent(isSuccess = true)
                    userSwitched.value = true
                }

                is Result.Error -> {
                    sendSwitchProfileEvent(
                        isSuccess = false,
                        errorMessage = result.error.message ?: "",
                    )
                    errorEvent.postValue(result.error.toEvent())
                }
            }
        }
    }

    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let { deviceId = it }
            }
        }
    }

    /** toggle music mute-unMute */
    fun toggleMainIntro() {
        if (isMute.value == false) {
            muteBackgroundMusic()
            isMute.value = true
            setMusicStateUseCase(true)
        } else {
            unMuteBackgroundMusic()
            isMute.value = false
            setMusicStateUseCase(false)
        }
    }

    /** Background music initialization */
    fun initializeBackgroundMusicState(context: Context?) {
        context?.let {
            initializeMediaPlayer(it)
            isMute.value = readMusicStateUseCase()
            if (isMute.value!!) muteBackgroundMusic() else unMuteBackgroundMusic()
        }
    }

    /** Media player initialization */
    private fun initializeMediaPlayer(context: Context) {
        MusicManager.getInstance().initializeMediaPlayer(context, R.raw.home_audio, true)
    }

    private fun muteBackgroundMusic() {
        MusicManager.getInstance().muteMusic()
    }

    private fun unMuteBackgroundMusic() {
        MusicManager.getInstance().unMuteMusic()
    }

    /** get subscription time ends onCreate */
    private fun updateActiveSubscriptionStatus(authorized: Boolean) {
        if (authorized) {
            zypodCollaborationSubscriptionActivated.value = true
            return
        }

        getActiveSubscriptionUseCase(needUpdate = true)
            .onEach { result ->
                when (result) {
                    is Result.Success -> {
                        _subscriptionState.value = UiState.Data(result.data.toPresentation())
                        startSubscriptionTimer(result.data.remained / 1000)
                    }

                    is Result.Error -> {
                        _subscriptionState.value = UiState.Error(result.error)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun getSupportNumber() = getSupportNumberUseCase()

    /** Timer calculator */
    private fun startSubscriptionTimer(seconds: Long) {
        subscriptionTimerJob?.cancel()

        subscriptionTimerJob =
            viewModelScope.launch {
                var remaining = seconds
                while (remaining >= 0) {
                    Logger.d("FormattedTimeModel", "FormattedTimeModel is : $remaining")
                    val day = TimeUnit.SECONDS.toDays(remaining).toInt()
                    val hours = TimeUnit.SECONDS.toHours(remaining) - day * 24
                    val minute =
                        TimeUnit.SECONDS.toMinutes(remaining) -
                            TimeUnit.SECONDS.toHours(remaining) * 60
                    val second =
                        TimeUnit.SECONDS.toSeconds(remaining) -
                            TimeUnit.SECONDS.toMinutes(remaining) * 60
                    remainTimerModel.value = FormattedTimeUiModel(day, hours, minute, second)

                    delay(1000)
                    remaining--
                }
            }
    }

    /** event */
    private fun sendSwitchProfileEvent(isSuccess: Boolean, errorMessage: String = "") {
        sendEventUseCase(
            AppAnalyticsEvents.ProfileSwitch(
                sourceScreen = SourceScreens.PROFILE,
                isSuccess = isSuccess,
                errorMessage = errorMessage,
            )
        )
    }

    fun sendSubscriptionViewEvent() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.PROFILE))
    }

    fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = SourceScreens.PROFILE,
            )
        )
    }

    private fun sendRemoveFavoriteEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.FavoriteRemove(
                contentTitle = contentTitle,
                contentType = contentType,
            )
        )
    }

    fun onSelectChildClick() {
        sendEventUseCase(AppAnalyticsEvents.SelectChild(SourceScreens.PROFILE))
    }
}
