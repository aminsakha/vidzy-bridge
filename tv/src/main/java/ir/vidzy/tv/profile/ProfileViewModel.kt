package ir.vidzy.tv.profile

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Error.EmptyResult
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.usecase.GetAuthorizedChildrenUseCase
import ir.vidzy.domain.usecase.GetUserProfileUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.authentication.LogoutUseCase
import ir.vidzy.domain.usecase.authentication.SwitchAuthorizedChildUseCase
import ir.vidzy.domain.usecase.favorite.GetFavouritesUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavouritesUseCase
import ir.vidzy.domain.usecase.general.ReadMusicStateUseCase
import ir.vidzy.domain.usecase.general.SetMusicStateUseCase
import ir.vidzy.tv.coreUi.component.model.ProfileDetailModel
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.component.model.toProfileDetailModel
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.FormattedTimeModel
import ir.vidzy.tv.coreUi.model.UserModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadNoResult
import ir.vidzy.tv.coreUi.viewModel.loadResult
import ir.vidzy.tv.profile.components.model.ChildrenItemModel
import ir.vidzy.tv.profile.components.model.toChildrenItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val setMusicStateUseCase: SetMusicStateUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val switchAuthorizedChildUseCase: SwitchAuthorizedChildUseCase,
    private val getFavouritesUseCase: GetFavouritesUseCase,
    private val removeFromFavouritesUseCase: RemoveFromFavouritesUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val readMusicStateUseCase: ReadMusicStateUseCase,
    private val eventManager: EventManager
) : BaseViewModel<ProfileViewModel.State, ProfileViewModel.Event>(State()) {

    data class State(
        val loggedInChildProfile: UserModel? = null,
        val profileDetail: ProfileDetailModel? = null,
        val favouritesVideos: ImmutableList<VideoItemModel> = persistentListOf(),
        val isMute: Boolean = false,
        val subscriptionTimeEnds: Long = 0,
        val remainTimer: FormattedTimeModel? = null,
        val purchasedSubscriptionName: String? = null,
        var authorizedChildrenList: ImmutableList<UserModel> = persistentListOf(),
        var authorizedChildrenState: UiState<List<User>> = UiState.NotLoaded,
        var switchAuthorizedChildState: UiState<String> = UiState.NotLoaded,
        val childrenList: ImmutableList<ChildrenItemModel> = persistentListOf(),
        val userSwitched: Boolean = false,
        val showSelectChild: Boolean = false,
        val showLogoutDialog: Boolean = false,
        var deviceId: String? = null,
        var removeFavouritesState: UiState<Unit> = UiState.NotLoaded,
        val isLogoutState: Boolean = false
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
        data object NotLoggedIn : Event
        data object UserLoggedOut : Event
    }

    fun onLaunch() {
        enterProfilePage()
        getChildProfile()
        getFirebaseToken()
        updateActiveSubscriptionStatus()
    }

    fun showLogoutDialog() {
        setState { copy(showLogoutDialog = true) }
    }

    fun hideLogoutDialog() {
        setState { copy(showLogoutDialog = false) }
    }

    fun getParentPhoneNumber() = profileRepositoryUseCase.getSavedMobileNumber()

    fun getChildProfile() {
        // no need to update from remote because updated in home page
        getUserProfileUseCase().onEach { result ->
            if (result == null) {
                if (!currentState.isLogoutState) handleError(Error.NotLoggedIn)
                return@onEach
            }
            setState {
                copy(
                    loggedInChildProfile = result.toPresentation(),
                    profileDetail = result.toProfileDetailModel()
                )
            }
            getAuthorizedChildren()
            getFavourites()
        }.launchIn(viewModelScope)
    }

    fun getUserName(): String? = currentState.loggedInChildProfile?.name

    fun getUserAge(): Int = currentState.loggedInChildProfile?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = currentState.loggedInChildProfile?.avatar

    fun getChildSsoId() = currentState.loggedInChildProfile?.ssoId

    fun authorizedChildrenListIsLoaded() = currentState.authorizedChildrenList.isNotEmpty()


    // favourites
    private fun getFavourites() {
        loadResult(
            state = UiState.NotLoaded,
            call = {
                getFavouritesUseCase(1, 50)
            },
            result = {
                it.onData { data ->
                    Logger.d("favourites", "getFavourites size is : ${data.size} ")
                    if (!data.isNullOrEmpty()) {
                        setState {
                            copy(favouritesVideos = data.map { it.toVideoItemModel() }
                                .toImmutableList())
                        }
                    } else {
                        setState { copy(favouritesVideos = emptyList<VideoItemModel>().toImmutableList()) }
                    }
                }
                it.onError { e ->
                    if (e.error == EmptyResult)
                        setState { copy(favouritesVideos = emptyList<VideoItemModel>().toImmutableList()) }
                }
            }
        )
    }

    fun removeFromFavourites(entityId: Long, postId: Long) {
        loadResult(
            state = currentState.removeFavouritesState,
            call = {
                removeFromFavouritesUseCase(
                    entityId,
                    postId
                )
            },
            result = {
                setState { copy(removeFavouritesState = it) }
                it.onData {
                    sendEvent(
                        Event.Toast(
                            KidzyToastModel(
                                textRes = R.string.video_remove_from_favourite
                            )
                        )
                    )
                    getFavourites()
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
        )
    }

    /**
     * Log out
     */
    fun logout() {
        hideLogoutDialog()
        loadNoResult(
            call = { logoutUseCase() },
            result = { result ->
                when (result) {
                    is Result.Success -> {
                        sendEvent(Event.UserLoggedOut)
                        setState { copy(isLogoutState = true) }
                    }

                    is Result.Error -> {
                        handleError(result.error)
                    }
                }
            }
        )
    }

    /**
     *  switch account
     */

    private fun getAuthorizedChildren() {
        loadResult(
            state = currentState.authorizedChildrenState,
            call = { getAuthorizedChildrenUseCase() },
            result = {
                setState { copy(authorizedChildrenState = it) }
                it.onData { data ->
                    setState {
                        copy(
                            childrenList = data.map { dependentUser -> dependentUser.toChildrenItemModel() }
                                .toImmutableList(),
                            authorizedChildrenList = data.map { children -> children.toPresentation() }
                                .toImmutableList()
                        )
                    }
                }
                it.onError { e ->
                    sendEvent(
                        Event.Toast(
                            KidzyToastModel(
                                text = e.error.message
                            )
                        )
                    )
                }
            }
        )
    }


    fun switchAuthorizedChild(ssoId: Long) {
        loadResult(
            state = currentState.switchAuthorizedChildState,
            call = { switchAuthorizedChildUseCase(ssoId, currentState.deviceId) },
            result = {
                setState { copy(switchAuthorizedChildState = it) }
                it.onData {
                    getChildProfile()
                    setState {
                        copy(
                            userSwitched = true,
                            showSelectChild = false
                        )
                    }
                    getAuthorizedChildren()
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
        )
    }


    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let {
                    setState { copy(deviceId = it) }
                }
            }
        }
    }


    /**
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        if (!currentState.isMute) {
            muteBackgroundMusic()
            setState { copy(isMute = true) }
            setMusicStateUseCase(true)
        } else {
            unMuteBackgroundMusic()
            setState { copy(isMute = false) }
            setMusicStateUseCase(false)
        }
    }

    /**
     * Background music initialization
     */
    fun initializeBackgroundMusicState(context: Context?) {
        context?.let {
            initializeMediaPlayer(it)
            setState { copy(isMute = readMusicStateUseCase()) }
            if (currentState.isMute)
                muteBackgroundMusic()
            else
                unMuteBackgroundMusic()
        }

    }

    /**
     * Media player initialization
     */
    private fun initializeMediaPlayer(context: Context) {
//        MusicManager.getInstance().initializeMediaPlayer(context, R.raw.home_audio, true)
    }

    private fun muteBackgroundMusic() {
//        MusicManager.getInstance().muteMusic()
    }

    private fun unMuteBackgroundMusic() {
//        MusicManager.getInstance().unMuteMusic()
    }


    /**
     * get subscription time ends onCreate
     */

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            getLastActiveSubscriptionOfUserRemainedTime()
            getSubscriptionTimeEnds()
            subscriptionRepositoryUseCase.updateSubscriptionStatus()
            getSubscriptionTimeEnds()
        }
    }

    private fun getLastActiveSubscriptionOfUserRemainedTime() {
        loadResult(
            state = UiState.NotLoaded,
            call = { subscriptionRepositoryUseCase.getActiveSubscriptionOfUserInfo() },
            result = {
                it.onData { data ->
                    calculateSubscriptionTimer(data.remained / 1000)
                    setState { copy(purchasedSubscriptionName = data.name) }
                }
            }
        )
    }

    private fun getSubscriptionTimeEnds() {
        setState { copy(subscriptionTimeEnds = subscriptionRepositoryUseCase.getSubscriptionTimeEnds()) }
    }

    fun getSupportNumber() = profileRepositoryUseCase.getSupportNumber()

    /**
     * Timer calculator
     */
    private fun calculateSubscriptionTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute =
            TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second =
            TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60
        setState { copy(remainTimer = FormattedTimeModel(day, hours, minute, second)) }
    }

    fun decreaseRemainingTimer() {
        val decreasedRemainingTimeSeconds = currentState.remainTimer?.getTimeSec()?.minus(1)
        decreasedRemainingTimeSeconds?.let {
            calculateSubscriptionTimer(decreasedRemainingTimeSeconds)
        }

    }

    /**
     * event
     */

    fun enterProfilePage() {
        eventManager.enterProfilePage()
    }

    fun sendOpenSubscriptionFromProfilePage() {
        eventManager.openSubscriptionFromProfilePage()
    }

    fun clickOnMenuProfileEvent() {
        eventManager.clickOnMenuProfileEvent()
    }


    /**
     * setting
     */
    fun settingIconIsClicked(): Boolean {
        return profileRepositoryUseCase.settingIconIsClicked()
    }

    fun setSettingIconIsClicked() {
        profileRepositoryUseCase.setSettingIconIsClicked()
    }

    private fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            sendEvent(Event.NotLoggedIn)
        else
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        text = error.message
                    )
                )
            )
    }


}