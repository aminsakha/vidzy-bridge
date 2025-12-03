package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.response.ConfirmOtpForParentResponseDto
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

internal fun UserEntity.toDomain(isCached: Boolean): User {
    return User(
        ssoId = id,
        username = username,
        name = name,
        avatar = image,
        age = age,
        gender = gender,
        userType = if (isChild == true) UserType.CHILD else UserType.PARENT,
        isAuthorized = isAuthorized ?: false,
        phoneNumber = phoneNumber,
        isCached = isCached
    )
}


internal fun ConfirmOtpForParentResponseDto.toEntity(mobileNumber: String?): UserEntity{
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