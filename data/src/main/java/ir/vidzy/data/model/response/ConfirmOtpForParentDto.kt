package ir.vidzy.data.model.response

import ir.vidzy.data.model.entity.UserEntity

data class ConfirmOtpForParentDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val idToken: String,
    val ssoId: String,
    val userId: Long,
    val username: String,
    val firstname: String,
    val lastname: String,
    val picture: String,
)

internal fun ConfirmOtpForParentDto.toEntity(mobileNumber: String?): UserEntity {
    return UserEntity(
        id = ssoId.toLong(),
        username = username,
        name = firstname + lastname,
        image = picture,
        age = 0,
        gender = 0,
        isAuthorized = false,
        isChild = false,
        phoneNumber = mobileNumber
    )
}
