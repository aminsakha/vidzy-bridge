package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.UserEntity
import ir.vidzy.data.model.entity.VideoEntity
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video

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

internal fun Video.toEntity(): VideoEntity {
    return VideoEntity(
        postId,
        entityId,
        name,
        description,
        hasSubscription,
        thumbnail,
        videoHash,
        downloadState!!,
        downloadedBytes!!,
        size!!, downloadLink, phoneNumber = phoneNumber
    )
}