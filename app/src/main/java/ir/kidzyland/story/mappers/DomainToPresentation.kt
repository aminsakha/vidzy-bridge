package ir.kidzyland.story.mappers

import ir.kidzyland.domain.models.*
import ir.kidzyland.story.model.*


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

internal fun StoryInfo.toPresentation(): StoryInfoModel {
    return StoryInfoModel(
        ageRange,
        audioFile,
        audioTitle,
        availableCount,
        characterName,
        childDescription,
        collectionPersianName,
        coverImage,
        displayMode,
        englishName,
        narrators,
        parentsDescription,
        persianName,
        previewImage,
        price,
        studio,
        summaryFile,
        text
    )
}

internal fun Story.toPresentation(): StoryModel {
    return StoryModel(
        id,
        entityId,
        imagesGallery,
        numOfComments,
        numOfDisLikes,
        numOfFavorites,
        numOfLikes,
        numOfShare,
        storyCollectionId,
        tags,
        timelineId,
        storyInfo = storyInfo?.toPresentation()
    )
}
