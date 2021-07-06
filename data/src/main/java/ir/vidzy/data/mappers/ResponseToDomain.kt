package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.ConfirmOTPResponse
import ir.vidzy.data.model.response.EpisodeItem
import ir.vidzy.data.model.response.SeasonItem
import ir.vidzy.data.model.response.SerialItem
import ir.vidzy.domain.model.Episode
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
        entityId = entityId,
        name= name,
        description = description,
        price = price,
        thumbnail = thumbnailImageHash
    )
}

internal fun SeasonItem.toDomain(): Season {
    return Season(
        entityId = entityId,
        name= name,
        description = description,
        price = price,
        thumbnail = thumbnailImageHash,
        episodes = episodes?.map { it.toDomain() }
    )
}

internal fun EpisodeItem.toDomain(): Episode {
    return Episode(
        entityId = entityId,
        name= name,
        description = description,
        price = price,
        thumbnail = thumbnailImageHash,
        videoHash = videoHash
    )
}