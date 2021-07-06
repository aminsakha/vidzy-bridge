package ir.vidzy.app.mappers

import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.domain.model.Episode
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.User

/**
 * User
 */
fun User.toPresentation(): UserModel {
    return UserModel(
        userId = userId,
        fullName = getDisplayName(),
        avatar = avatar,
        age = age
    )
}


/**
 * Serial
 */
fun Serial.toPresentation(): SerialModel {
    return SerialModel(
        id = entityId,
        name = name,
        image = thumbnail
    )
}

fun Season.toPresentation(): SeasonModel {
    return SeasonModel(
        id = entityId,
        title = name,
        image = thumbnail,
        episodes = episodes?.map { it.toPresentation() }
    )
}

fun Episode.toPresentation(): VideoModel {
    return VideoModel(
        id = entityId,
        title = name,
        image = thumbnail,
        videoHash = videoHash
    )
}