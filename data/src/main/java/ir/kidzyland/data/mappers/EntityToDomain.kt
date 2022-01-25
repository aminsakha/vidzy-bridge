package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.domain.models.User

internal fun UserEntity.toDomain(): User {
    return User(
        userId = id,
        ssoId = ssoId,
        token = token,
        username = username,
        nickName = nickName,
        firstName = firstName,
        lastName = lastName,
        picture = picture,
        age = age
    )
}
