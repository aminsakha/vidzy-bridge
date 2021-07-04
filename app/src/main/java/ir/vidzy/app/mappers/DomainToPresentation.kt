package ir.vidzy.app.mappers

import ir.vidzy.app.model.UserModel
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