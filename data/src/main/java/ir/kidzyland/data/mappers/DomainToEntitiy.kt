package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserType

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = ssoId,
        username = username,
        name = name,
        age = age ?: 0,
        gender = gender?:0,
        image = avatar,
        isAuthorized = isAuthorized,
        isChild = userType == UserType.CHILD,
        phoneNumber = phoneNumber
    )
}