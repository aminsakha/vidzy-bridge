package ir.vidzy.data.model.response

import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

data class UserResponseDto(
    val ssoId: Long,
    val userId: Int?,
    val username: String,
    val age: Int?,
    val name: String?,
    val image: String?,
    val gender: Int?,
    val authorized: Boolean,
)

internal fun UserResponseDto.toDomain(isCached: Boolean): User {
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
