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

internal fun StoryItem.toDomain(): Story {
    return Story(
        id = id,
        entityId = entityId,
        imagesGallery = imagesGallery,
        numOfComments = numOfComments,
        numOfDisLikes = numOfDisLikes,
        numOfFavorites = numOfFavorites,
        numOfLikes = numOfLikes,
        numOfShare = numOfShare,
        storyCollectionId = storyCollectionId,
        tags = tags,
        timelineId = timelineId,
        storyInfo = fields.toDomain()
    )
}

internal fun StoryInfoItem.toDomain(): StoryInfo {
    return StoryInfo(
        ageRange = ageRange?.value,
        audioFile = audioFile?.value,
        audioTitle = audioTitle?.value,
        availableCount = availableCount?.value,
        characterName = characterName?.value,
        childDescription = childDescription?.value,
        collectionPersianName = collectionPersianName?.value,
        coverImage = coverImage?.value,
        displayMode = displayMode?.value,
        englishName = englishName?.value,
        narrators = narrators?.value,
        parentsDescription = parentsDescription?.value,
        persianName = persianName?.value,
        previewImage = previewImage?.value,
        price = price?.value,
        studio = studio?.value,
        summaryFile = summaryFile?.value,
        text = text?.value
    )
}

