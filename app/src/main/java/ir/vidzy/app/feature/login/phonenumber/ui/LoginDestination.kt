package ir.vidzy.app.feature.login.phonenumber.ui

sealed interface LoginDestination {
  data object PhoneNumber : LoginDestination

  data class Otp(val phoneNumber: String) : LoginDestination

  data object SelectChild : LoginDestination
}
