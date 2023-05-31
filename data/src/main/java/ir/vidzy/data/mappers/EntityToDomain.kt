package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.entity.VideoEntity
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

internal fun VideoEntity.toDomain(): Video {
    return Video(
        postId,
        entityId,
        ProductType.Episode,
        name,
        description,
        0,
        hasSubscription,
        thumbnail,
        false,
        videoHash,
        ageRange = null,
        null,
        0, null,
        downloadState,
        downloadedBytes = downloadedBytes,
        size,
        downloadLink, phoneNumber
    )
}