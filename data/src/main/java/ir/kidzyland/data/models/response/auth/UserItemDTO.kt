package ir.kidzyland.data.models.response.auth

import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType

data class UserItemDTO(
    val ssoId: Long,
    val userId: Int?,
    val username: String,
    val age: Int?,
    val name: String?,
    val image: String?,
    val gender: Int?,
    val authorized: Boolean,
)

internal fun UserItemDTO.toDomain(isCached: Boolean): User {
    return User(
        ssoId = ssoId,
        username = username,
        age = age,
        name = name,
        avatar = image,
        gender = gender,
        userType = UserType.CHILD,
        isAuthorized = authorized,
        isCached = isCached,
        phoneNumber = null,
    )
}
