package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.domain.model.User

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = userId,
        token = token,
        username = username,
        firstName = firstName,
        lastName = lastName,
        nickName = nickName,
        avatar = avatar,
        age = age
    )
}