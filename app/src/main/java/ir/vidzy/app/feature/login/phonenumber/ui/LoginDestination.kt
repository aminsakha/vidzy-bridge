package ir.vidzy.app.feature.login.phonenumber.ui

import ir.vidzy.domain.model.User

sealed interface LoginDestination {
    data object PhoneNumber : LoginDestination

    data class Otp(val phoneNumber: String) : LoginDestination

    data class SelectChild(val authorizedChildren: List<User>) : LoginDestination
}
