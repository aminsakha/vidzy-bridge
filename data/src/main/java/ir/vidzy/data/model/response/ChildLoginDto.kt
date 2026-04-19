package ir.vidzy.data.model.response

import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

data class ChildLoginDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val age: Int,
    val gender: Int,
    val image: String,
    val name: String?,
    val ssoId: String,
    val userId: String,
    val username: String,
)

internal fun ChildLoginDto.toDomain(phoneNumber: String): User {
    return User(
        ssoId = ssoId.toLong(),
        username = username,
        name = name,
        avatar = image,
        age = age,
        gender = gender,
        userType = UserType.CHILD,
        isAuthorized = true,
        phoneNumber = phoneNumber,
        isCached = false,
    )
}
