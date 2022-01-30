package ir.kidzyland.story.mappers

import ir.kidzyland.domain.models.*
import ir.kidzyland.story.model.AvatarsModel
import ir.kidzyland.story.model.DependentUserModel
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel


/**
 * User
 */
fun User.toPresentation(): UserModel {
    return UserModel(
        userId = userId,
        fullName = getFullname(),
        avatar = picture,
        age = age
    )
}


/**
 * DependentUser
 */
fun DependentUser.toPresentation(): DependentUserModel {
    return DependentUserModel(
        avatar = avatar.toString(),
        nickname = nickname.toString(),
        privateInfo = privateInfo,
        ssoId = ssoId,
        userId = userId,
        username = username
    )
}

/**
 * Avatars
 */

fun AvatarCategory.toPresentation(): AvatarsModel {
    return AvatarsModel(
        categoryIcon = imageHash,
        categoryAvatars = avatars.map { it.toPresentation() }.toMutableList()
    )
}

fun Avatar.toPresentation(): String {
    return this.imageHash
}


/**
 * Update
 */
internal fun UpdateInfo.toPresentation(): UpdateInfoModel {
    return UpdateInfoModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink,
        adminMobileNumber
    )
}