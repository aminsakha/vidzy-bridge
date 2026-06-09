package ir.vidzy.app.feature.login.phonenumber.ui

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import javax.inject.Inject

@HiltViewModel
class PhoneNumberViewModel @Inject constructor() :
  MviViewModel<PhoneNumberContract.State, PhoneNumberContract.Action, PhoneNumberContract.Effect>(
    initialUiState = PhoneNumberContract.State()
  ) {

  override fun onAction(action: PhoneNumberContract.Action) {

    when (action) {
      is PhoneNumberContract.Action.PhoneNumberChanged -> onPhoneNumberChanged(action.phoneNumber)

      PhoneNumberContract.Action.SubmitClicked -> onSubmitClicked()
    }
  }

  private fun onPhoneNumberChanged(phoneNumber: String) {

    updateUiState {
      copy(phoneNumber = phoneNumber, isSubmitEnabled = phoneNumber.length == PHONE_NUMBER_LENGTH)
    }
  }

  private fun onSubmitClicked() {
    val currentState = uiState.value
    if (!currentState.isSubmitEnabled) {
      emitSideEffect(PhoneNumberContract.Effect.ShowMessage(UiText.initial()))
      return
    }
    emitSideEffect(PhoneNumberContract.Effect.NavigateToOtp)
  }

  companion object {
    private const val PHONE_NUMBER_LENGTH = 11
  }
}
