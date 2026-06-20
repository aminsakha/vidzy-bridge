package ir.kidzyland.data.models.response.auth

import ir.kidzyland.domain.models.auth.VerifyOtpForParent

data class VerifyOtpForParentDTO(
    val accessToken: String?,
    val refreshToken: String?,
    val expiresIn: Int?,
    val firstname: String?,
    val idToken: String?,
    val lastname: String?,
    val picture: String?,
    val ssoId: String?,
    val userId: Long?,
    val username: String?,
)

fun VerifyOtpForParentDTO.toDomain() =
    VerifyOtpForParent(
        accessToken = accessToken ?: "",
        refreshToken = refreshToken ?: "",
        expiresIn = expiresIn ?: 120,
        firstname = firstname ?: "",
        idToken = idToken ?: "",
        lastname = lastname ?: "",
        picture = picture ?: "",
        ssoId = ssoId ?: "",
        userId = userId ?: 0,
        username = username ?: "",
    )
