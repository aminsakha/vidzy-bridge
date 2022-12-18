package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserMetaData

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = userId,
        ssoId = ssoId,
        token = token,
        username = username,
        firstName = firstName,
        lastName = lastName,
        nickName = nickName,
        picture = picture,
        age = age?:0
    )
}