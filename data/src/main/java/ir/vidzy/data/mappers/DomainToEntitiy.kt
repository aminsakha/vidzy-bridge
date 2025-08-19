package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = ssoId,
        username = username,
        name = name,
        image = avatar,
        age = age ?: 0,
        gender = gender ?: 0,
        isAuthorized = isAuthorized,
        isChild = userType == UserType.CHILD,
        phoneNumber = phoneNumber
    )
}