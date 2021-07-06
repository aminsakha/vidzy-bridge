package ir.vidzy.app.mappers

import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.extension.createImageUrlFromHash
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