package ir.kidzyland.story.feature.login

import ir.kidzyland.domain.models.profile.User

internal sealed interface LoginDestination {
    data object PhoneNumber : LoginDestination

    data class Otp(
        val mobileNumber: String,
        val expiresInSeconds: Int,
    ) : LoginDestination

    data class SelectChild(val authorizedChildren: List<User>) : LoginDestination
}
