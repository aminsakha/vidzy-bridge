package ir.vidzy.app.feature.login.phonenumber.ui

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.onlyContainNumber
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.authentication.GetSavesMobileNumberUseCase
import ir.vidzy.domain.usecase.authentication.RequestParentOtpUseCase
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class PhoneNumberViewModel
@Inject
constructor(
  private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
  private val requestParentOtpUseCase: RequestParentOtpUseCase,
  private val sendEventUseCase: ISendEventUseCase,
) :
  MviViewModel<PhoneNumberContract.State, PhoneNumberContract.Action, PhoneNumberContract.Effect>(
    initialUiState = PhoneNumberContract.State()
  ) {

  init {
    loadSavedPhoneNumber()
    sendEventUseCase(AppAnalyticsEvents.StartLogin(AppAnalyticsEvents.LoginType.MANUAL))
  }

  override fun onAction(action: PhoneNumberContract.Action) {

    when (action) {
      is PhoneNumberContract.Action.PhoneNumberChanged -> updatePhoneNumber(action.phoneNumber)

      PhoneNumberContract.Action.SubmitButtonClicked -> onSubmitClicked()

      PhoneNumberContract.Action.BackClicked ->
        emitSideEffect(PhoneNumberContract.Effect.NavigateBack)
    }
  }

  private fun loadSavedPhoneNumber() {
    viewModelScope.launch {
      getSavesMobileNumberUseCase()?.let { savedPhoneNumber ->
        if (uiState.value.phoneNumber.isEmpty()) {
          updatePhoneNumber(savedPhoneNumber)
        }
      }
    }
  }

  private fun updatePhoneNumber(phoneNumber: String) {
    val limitedPhoneNumber = phoneNumber.take(PHONE_NUMBER_LENGTH)
    updateUiState {
      copy(
        phoneNumber = limitedPhoneNumber,
        isSubmitButtonEnabled = limitedPhoneNumber.length == PHONE_NUMBER_LENGTH,
        hasPhoneNumberError = false,
      )
    }
  }

  private fun onSubmitClicked() {
    val currentState = uiState.value
    if (currentState.isLoading) return

    val validationMessage = validatePhoneNumber(currentState.phoneNumber)
    if (validationMessage != null) {
      updateUiState { copy(hasPhoneNumberError = true) }
      emitSideEffect(PhoneNumberContract.Effect.ShowMessage(validationMessage))
      return
    }

    requestOtpForParent(currentState.phoneNumber)
  }

  private fun validatePhoneNumber(phoneNumber: String): UiText? {
    return when {
      phoneNumber.isEmpty() -> UiText.StringResource(R.string.login_mobile_error_empty)
      !phoneNumber.startsWith(PHONE_NUMBER_START) ->
        UiText.StringResource(R.string.login_mobile_error_without_zero)

      phoneNumber.length < PHONE_NUMBER_LENGTH ->
        UiText.StringResource(R.string.login_mobile_error_short)

      !phoneNumber.onlyContainNumber() ->
        UiText.StringResource(R.string.login_mobile_error_not_number)

      else -> null
    }
  }

  private fun requestOtpForParent(parentPhoneNumber: String) {
    updateUiState { copy(isLoading = true) }

    viewModelScope.launch {
      val result = requestParentOtpUseCase(parentPhoneNumber)

      updateUiState { copy(isLoading = false) }

      when (result) {
        is Result.Success -> {
          sendEventUseCase(AppAnalyticsEvents.RequestOtp)
          emitSideEffect(PhoneNumberContract.Effect.NavigateToOtp(parentPhoneNumber))
        }

        is Result.Error -> {
          emitSideEffect(PhoneNumberContract.Effect.ShowMessage(result.error.toLoginUiText()))
        }
      }
    }
  }

  internal fun Error.toLoginUiText(): UiText {
    return when (this) {
      is Error.ServerError ->
        message?.takeIf { it.isNotBlank() }?.let { UiText.DynamicString(it) }
          ?: UiText.StringResource(R.string.error_server_unknown)

      Error.Internet -> UiText.StringResource(R.string.error_no_network)
      Error.TokenExpired -> UiText.StringResource(R.string.error_token_expired)
      Error.NotLoggedIn -> UiText.StringResource(R.string.error_not_login)
      Error.AccessDenied -> UiText.StringResource(R.string.error_access_denied)
      else -> UiText.StringResource(R.string.error_server_unknown)
    }
  }

  companion object {
    private const val PHONE_NUMBER_LENGTH = 11
    private const val PHONE_NUMBER_START = "09"
  }
}
