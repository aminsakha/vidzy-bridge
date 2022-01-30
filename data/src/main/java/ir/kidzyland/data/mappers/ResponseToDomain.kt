package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.response.*
import ir.kidzyland.domain.models.*


internal fun ConfirmOTPResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        picture = null,
        age = 0
    )
}


/**
 *  DependentUser
 */
internal fun DependentUserItem.toDomain(): DependentUser {
    return DependentUser(
        userId = userId,
        ssoId = ssoId,
        avatar = avatar,
        nickname = nickname,
        privateInfo = privateInfo,
        username = username
    )
}



/**
 * Profile
 */

internal fun ProfileResponse.toDomain(accessToken: String): User {
    return User(
        userId = entity.userId,
        ssoId = entity.ssoId,
        token = accessToken,
        username = entity.username,
        nickName = entity.nickName,
        firstName = entity.firstName,
        lastName = entity.lastName,
        picture = entity.profileImage,
        age = entity.age
    )
}


/**
 * Avatar
 */

internal fun AvatarCat.toDomain(): AvatarCategory {
    return AvatarCategory(
        name = name,
        imageHash = avatars[0].picture,
        avatars = avatars.map { it.toDomain() })
}

internal fun AvatarItem.toDomain(): Avatar {
    return Avatar(imageHash = picture)
}

/**
 * Update App
 */

internal fun UpdateItem.toDomain(currentVersionCode: Int): UpdateInfo {
    val isUpdateReady = try {
        lastVersion.value.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        leastVersion.value.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }

    val newFeature = newFeatures?.let {
        it.value.split(",")
    } ?: run {
        arrayListOf()
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title.value, description.value, link.value, newFeature.toMutableList(),
        podBoxLink = podBoxLink?.value.toString(),
        adminMobileNumber = adminMobileNumber.value
    )
}

