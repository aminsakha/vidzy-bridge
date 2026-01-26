package ir.kidzyland.data.models.response

import ir.kidzyland.domain.models.ChildLogin
import ir.kidzyland.domain.models.OTPResponse
import ir.kidzyland.domain.models.RefreshToken
import ir.kidzyland.domain.models.VerifyOtpForParent


data class RequestOTPResponse(
    val keyId: String,
    val expires_in: Int?
)

fun RequestOTPResponse.toDomain() = OTPResponse(
    keyId = keyId,
    expiresIn = expires_in ?: 120
)

data class VerifyOtpForParentResponse(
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

fun VerifyOtpForParentResponse.toDomain() = VerifyOtpForParent(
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

data class ChildLoginResponse(
    val accessToken: String?,
    val refreshToken: String?,
    val expiresIn: Int?,
    val age: Int?,
    val gender: Int?,
    val image: String?,
    val name: String?,
    val ssoId: String?,
    val userId: String?,
    val username: String?
)

fun ChildLoginResponse.toDomain() = ChildLogin(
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

data class RefreshTokenItem(
    var singleResult: RefreshTokenResponse,
)

data class RefreshTokenResponse(
    var accessToken: String,
    val refreshToken: String,
    val idToken: String,
)

fun RefreshTokenResponse.toDomain() = RefreshToken(
    accessToken = accessToken,
    refreshToken = refreshToken,
    idToken = idToken
)
