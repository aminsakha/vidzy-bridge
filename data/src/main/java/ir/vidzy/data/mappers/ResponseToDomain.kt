package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.ConfirmOTPResponse
import ir.vidzy.data.model.response.VideoItem
import ir.vidzy.data.model.response.SeasonItem
import ir.vidzy.data.model.response.SerialItem
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.User

/**
 * Profile
 */

internal fun ConfirmOTPResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        avatar = null,
        age = 0
    )
}

/**
 * Serial, Season, Episode
 */

internal fun SerialItem.toDomain(): Serial {
    return Serial(
        postId = postId,
        entityId = entityId,
        name= name,
        description = description,
        price = price,
        thumbnail = thumbnailImageHash
    )
}

internal fun SeasonItem.toDomain(): Season {
    return Season(
        postId = postId,
        entityId = entityId,
        name= name,
        description = description,
        price = price,
        thumbnail = thumbnailImageHash,
        episodes = episodes?.map { it.toDomain() }
    )
}

internal fun VideoItem.toDomain(): Video {
    return Video(
        postId = postId,
        entityId = entityId,
        name= name,
        description = description,
        price = price,
        thumbnail = thumbnailImageHash,
        videoHash = videoHash
    )
}