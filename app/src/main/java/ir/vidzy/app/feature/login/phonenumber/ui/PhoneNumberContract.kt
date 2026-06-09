package ir.vidzy.app.feature.login.phonenumber.ui

import ir.kidzyland.core.ui.common.UiText

object PhoneNumberContract {

  data class State(
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false,
  )

  sealed interface Action {
    data class PhoneNumberChanged(val phoneNumber: String) : Action

    data object SubmitClicked : Action
  }

  sealed interface Effect {
    data object NavigateToOtp : Effect

    data class ShowMessage(val message: UiText) : Effect
  }
}
