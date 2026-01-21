package ir.vidzy.tv.login

import android.text.TextUtils
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import ir.vidzy.domain.usecase.authentication.GetSavesMobileNumberUseCase
import ir.vidzy.domain.usecase.authentication.GetSavesUserNameUseCase
import ir.vidzy.domain.usecase.authentication.RequestParentOtpUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.ext.onlyContainNumber
import ir.vidzy.tv.coreUi.model.UpdateInfoModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnterPhoneNumberViewModel @Inject constructor(
    private val requestParentOtpUseCase: RequestParentOtpUseCase,
    private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
    private val getSavesUserNameUseCase: GetSavesUserNameUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val eventManager: EventManager
) : BaseViewModel<EnterPhoneNumberViewModel.State, EnterPhoneNumberViewModel.Event>(State()) {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
    }

    data class State(
        val requestOtpState: UiState<Int> = UiState.NotLoaded,
        val mobileNumber: String = "",
        val username: String = "",
        val userAge: Int = 1,
        val userAvatar: String = "",
        val avatars: ImmutableList<String> = persistentListOf(),
        val updateReady: UpdateInfoModel? = null,
        val dataCleared: Boolean = false,
        val mobileError: Boolean = false,
        var isNewUser: Boolean = true,
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
        data object NavigateToProfileScreen : Event
        data class NavigateToEnterOtpScreen(val phoneNumber: String, val otpTimer: Int) : Event
    }

    fun setMobileNumber(mobileNumber: String) {
        setState { copy(mobileNumber = mobileNumber) }
    }

    init {
        getSavedLoggedInData()
    }

    /**
     * Request for OTP base on the login flow, new child login or the old one!
     */

    fun requestForOtpCode() {
        if (!isMobileNumberValid())
            return

        requestOtpForParent(currentState.mobileNumber)
    }

    private fun requestOtpForParent(parentPhoneNumber: String) {
        loadResult(
            state = currentState.requestOtpState,
            call = {
                requestParentOtpUseCase(parentPhoneNumber)
            },
            result = {
                setState { copy(requestOtpState = it) }
                it.onData { data ->
                    viewModelScope.launch {
                        sendOtpCodeEvent()
                        sendEvent(
                            Event.NavigateToEnterOtpScreen(
                                phoneNumber = currentState.mobileNumber,
                                otpTimer = data
                            )
                        )
                    }
                }
                it.onError { e ->
                    when (e.error) {
                        is Error.TestUser -> {
                            sendEvent(Event.NavigateToProfileScreen)
                        }

                        else -> {
                            sendEvent(
                                Event.Toast(
                                    KidzyToastModel(
                                        text = e.error.message,
                                        state = KidzyToastState.Error
                                    )
                                )
                            )
                        }
                    }
                }
            }
        )
    }

    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            getSavesMobileNumberUseCase()?.let {
                setState { copy(mobileNumber = it) }
            }

            getSavesUserNameUseCase()?.let {
                setState { copy(username = it) }
            }
        }
    }

    // Validators
    private fun isMobileNumberValid(): Boolean {
        when {
            TextUtils.isEmpty(currentState.mobileNumber) -> sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_mobile_error_empty,
                        state = KidzyToastState.Error
                    )
                )
            )

            !currentState.mobileNumber.startsWith("09") -> sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_mobile_error_without_zero,
                        state = KidzyToastState.Error
                    )
                )
            )

            currentState.mobileNumber.length < MOBILE_NUMBER_LENGTH -> sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_mobile_error_short,
                        state = KidzyToastState.Error
                    )
                )
            )

            !currentState.mobileNumber.onlyContainNumber() -> sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_mobile_error_not_number,
                        state = KidzyToastState.Error
                    )
                )
            )


            else -> {
                setState { copy(mobileError = false) }
                return true
            }
        }

        setState { copy(mobileError = true) }
        return false
    }

    private fun isUserAgeValid(): Boolean {
        if (currentState.userAge == 0) {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_user_age_error,
                        state = KidzyToastState.Error
                    )
                )
            )
            return false
        }
        return true
    }

    private fun isUserAvatarValid(): Boolean {
        if (currentState.userAvatar.isNullOrBlank()) {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_user_avatar_error,
                        state = KidzyToastState.Error
                    )
                )
            )
            return false
        }
        return true
    }

    /**
     * Check For Update
     */

    fun checkForUpdate() {
        loadResult(
            state = UiState.NotLoaded,
            call = {
                updateRepositoryUseCases.checkForUpdate(
                    BuildConfig.VERSION_CODE, BuildConfig.FLAVOR
                )
            },
            result = {
                it.onData { data ->
                    val updateInfoModel = data.toPresentation()
                    if (updateInfoModel.isUpdateReady) {
                        setState { copy(updateReady = updateInfoModel) }
                    } else {
                        if (updateInfoModel.isForceUpdate) {
                            // if update not ready, but forceUpdate is true, means user data cleared
                            setState { copy(dataCleared = true) }
                        }
                    }
                }
                it.onError {
                    Logger.d("Error in checking for update ")
                }
            }
        )
    }


    /**
     *  send events methods
     */

    fun sendOpenAppLoginModeEvent() {
        eventManager.openAppLoginMode()
    }

    private fun sendMobileNumberEvent() {
        eventManager.sendMobileNumber()
    }

    private fun sendOtpCodeEvent() {
        eventManager.sendOtpCode()
    }

    fun sendClickOnNoUpdateDialog() {
        eventManager.clickOnNoUpdateDialog()
    }

    fun sendClickOnYesUpdateDialog() {
        eventManager.clickOnYesUpdateDialog()
    }

    private fun sendGetChildrenEvent() {
        eventManager.sendGetChildren()
    }
}