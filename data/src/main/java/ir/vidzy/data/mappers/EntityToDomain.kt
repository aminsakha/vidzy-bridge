package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video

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