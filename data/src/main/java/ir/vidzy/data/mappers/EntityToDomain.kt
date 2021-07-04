package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.domain.model.User

internal fun UserEntity.toDomain(): User {
    return User(
        userId = id,
        token = token,
        username = username,
        nickName = nickName,
        firstName = firstName,
        lastName = lastName,
        avatar = avatar,
        age = age
    )
}