package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.VerifyOtpForParentResponse
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserType

internal fun UserEntity.toDomain(isCached: Boolean): User {
    return User(
        ssoId = id,
        username = username,
        avatar = image,
        age = age,
        gender = gender,
        name = name,
        userType = if (isChild == true) UserType.CHILD else UserType.PARENT,
        isAuthorized = isAuthorized ?: false,
        phoneNumber = phoneNumber,
        isCached = isCached
    )
}

internal fun VerifyOtpForParentResponse.toEntity(mobileNumber: String?): UserEntity {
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

