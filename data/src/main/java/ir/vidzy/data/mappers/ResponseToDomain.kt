package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.*
import ir.vidzy.domain.model.*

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

/**
 * Update App
 */

internal fun UpdateInfoResponse.toDomain(currentVersionCode: Int): UpdateInfo {
    val isUpdateReady = try {
        lastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        leastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title, description, link, newFeatures
    )
}