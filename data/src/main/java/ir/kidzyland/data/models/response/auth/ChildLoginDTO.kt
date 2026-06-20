package ir.kidzyland.data.models.response.auth

import ir.kidzyland.domain.models.profile.ChildLogin
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType

data class ChildLoginDTO(
    val accessToken: String?,
    val refreshToken: String?,
    val expiresIn: Int?,
    val age: Int?,
    val gender: Int?,
    val image: String?,
    val name: String?,
    val ssoId: String?,
    val userId: String?,
    val username: String?,
)

fun ChildLoginDTO.toDomain() =
    ChildLogin(
        accessToken = accessToken ?: "",
        refreshToken = refreshToken ?: "",
        expiresIn = expiresIn ?: 0,
        age = age ?: 0,
        gender = gender ?: 0,
        image = image ?: "",
        name = name ?: "",
        ssoId = ssoId ?: "",
        userId = userId ?: "",
        username = username ?: "",
    )

/** DependentUser */
internal fun ChildLoginDTO.toDomain(isAuthorized: Boolean, phoneNumber: String): User {
    return User(
        ssoId = ssoId?.toLong() ?: 0,
        username = username ?: "",
        name = name,
        age = age ?: 0,
        avatar = image,
        gender = gender,
        isAuthorized = isAuthorized,
        userType = UserType.CHILD,
        phoneNumber = phoneNumber,
        isCached = false,
    )
}
