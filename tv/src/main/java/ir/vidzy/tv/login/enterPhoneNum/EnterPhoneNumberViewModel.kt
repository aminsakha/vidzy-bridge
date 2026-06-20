package ir.vidzy.tv.login.enterPhoneNum

import android.text.TextUtils
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.usecase.authentication.GetSavesMobileNumberUseCase
import ir.vidzy.domain.usecase.authentication.RequestParentOtpUseCase
import ir.vidzy.domain.usecase.general.GetRemoteConfigUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.ext.onlyContainNumber
import ir.vidzy.tv.common.model.RemoteConfigInfoModel
import ir.vidzy.tv.common.model.toPresentation
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch

@HiltViewModel
class EnterPhoneNumberViewModel
@Inject
constructor(
    private val requestParentOtpUseCase: RequestParentOtpUseCase,
    private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) : BaseViewModel<EnterPhoneNumberViewModel.State, EnterPhoneNumberViewModel.Event>(State()) {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
    }

    data class State(
        val requestOtpState: UiState<Int> = UiState.NotLoaded,
        val mobileNumber: String = "",
        val userAge: Int = 1,
        val userAvatar: String = "",
        val avatars: ImmutableList<String> = persistentListOf(),
        val updateReady: RemoteConfigInfoModel? = null,
        val dataCleared: Boolean = false,
        val mobileError: Boolean = false,
        var isNewUser: Boolean = true,
    )

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event

        data object NavigateToProfileScreen : Event

        data class NavigateToEnterOtpScreen(val phoneNumber: String, val otpTimer: Int) : Event
    }

    fun setMobileNumber(mobileNumber: String) {
        setState { copy(mobileNumber = mobileNumber) }
    }

    init {
        getSavedLoggedInData()
    }

    /** Request for OTP base on the login flow, new child login or the old one! */
    fun requestForOtpCode() {
        if (!isMobileNumberValid()) return

        requestOtpForParent(currentState.mobileNumber)
    }

    private fun requestOtpForParent(parentPhoneNumber: String) {
        loadResult(
            state = currentState.requestOtpState,
            call = { requestParentOtpUseCase(parentPhoneNumber) },
            result = {
                setState { copy(requestOtpState = it) }
                it.onData { data ->
                    viewModelScope.launch {
                        sendEvent(
                            Event.NavigateToEnterOtpScreen(
                                phoneNumber = currentState.mobileNumber,
                                otpTimer = data,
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
                                    VidzyToastModel(
                                        text = e.error.message,
                                        state = VidzyToastState.Error,
                                    )
                                )
                            )
                        }
                    }
                }
            },
        )
    }

    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            getSavesMobileNumberUseCase()?.let { setState { copy(mobileNumber = it) } }
        }
    }

    // Validators
    private fun isMobileNumberValid(): Boolean {
        when {
            TextUtils.isEmpty(currentState.mobileNumber) ->
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(
                            textRes = R.string.login_mobile_error_empty,
                            state = VidzyToastState.Error,
                        )
                    )
                )

            !currentState.mobileNumber.startsWith("09") ->
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(
                            textRes = R.string.login_mobile_error_without_zero,
                            state = VidzyToastState.Error,
                        )
                    )
                )

            currentState.mobileNumber.length < MOBILE_NUMBER_LENGTH ->
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(
                            textRes = R.string.login_mobile_error_short,
                            state = VidzyToastState.Error,
                        )
                    )
                )

            !currentState.mobileNumber.onlyContainNumber() ->
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(
                            textRes = R.string.login_mobile_error_not_number,
                            state = VidzyToastState.Error,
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
                    VidzyToastModel(
                        textRes = R.string.login_user_age_error,
                        state = VidzyToastState.Error,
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
                    VidzyToastModel(
                        textRes = R.string.login_user_avatar_error,
                        state = VidzyToastState.Error,
                    )
                )
            )
            return false
        }
        return true
    }

    /** Check For Update */
    fun fetchRemoteConfig() {
        loadResult(
            state = UiState.NotLoaded,
            call = { getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR) },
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
            },
        )
    }
}
