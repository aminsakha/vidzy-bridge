package ir.kidzyland.story.mappers

import ir.kidzyland.domain.models.*
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.story.model.*


/**
 * User
 */
fun User.toPresentation(): UserModel {
    return UserModel(
        userId = userId,
        fullName = getFullName(),
        avatar = picture,
        age = age
    )
}

/**
 * DependentUser
 */
fun Child.toPresentation(): DependentUserModel {
    return DependentUserModel(
        avatar = avatar.toString(),
        nickname = nickname.toString(),
        privateInfo = true,
        ssoId = ssoId,
        userId = userId,
        username = username
    )
}

fun DependentUser.toPresentation(): DependentUserModel {
    return DependentUserModel(
        avatar = avatar.toString(),
        nickname = nickname.toString(),
        privateInfo = privateInfo,
        ssoId = ssoId.toLong(),
        userId = userId.toString(),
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
        adminMobileNumber,
        freeDownloadLimitCount,
        storyLimitCountForGuestUser,
        userChangedSliderTimerCount
    )
}

internal fun SingleStory.toPresentation(): StoryModel {

    var imagesGallery: List<String>? = null
    var imagesGalleryTimes: List<String>? = null

    imagesGalleryModels?.let {
        imagesGallery = mutableListOf()
        imagesGalleryTimes = mutableListOf()

        for (model in imagesGalleryModels!!) {
                (imagesGallery as MutableList<String>).add(model.hash)
                (imagesGalleryTimes as MutableList<String>).add(model.displayTime?:"")
        }
    }

    return StoryModel(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGallery = imagesGallery,
        imagesGalleryTimes = imagesGalleryTimes,
        storyCollectionId = storyCollectionId,
        tags = tags,
        timelineId = timelineId,
        hasSubscription = true,
        audioFile = audioFile,
        audioTitle = audioTitle,
        collectionPersianName = collectionPersianName,
        coverImage = coverImage,
        displayMode = displayMode,
        englishName = englishName,
        narrators = narrators,
        aboutStory = aboutStory,
        author = author,
        editor = editor,
        translator = translator,
        illustrator = illustrator,
        soundDesigner = soundDesigner,
        persianName = persianName,
        previewImage = previewImage,
        price = price,
        studio = studio,
        summaryFile = summaryFile,
        text = text,
        isFaved = isFaved,
        durationTime = durationTime,
        category = category,
        episode = episode,
        size = size,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState
    )
}

/**
 * Collection
 */
internal fun Collection.toPresentation(): CollectionModel {
    return CollectionModel(
        id, entityId, price, previewImage, persianName, coverImage
    )
}

/**
 * Tag Tree
 */
internal fun TagTree.toPresentation(): TagTreeModel {
    return TagTreeModel(
        id,
        name,
        displayName,
        image,
        iconSquare,
        children?.map { it.toPresentation() },
        code,
        level,
        order
    )
}

internal fun Tag.toPresentation(): TagModel {
    return TagModel(id, code, displayName, level, name, order)
}

/**
 * Banner
 */
internal fun Banner.toPresentation(): BannerModel {
    return BannerModel(
        id,
        entityId,
        bannerType,
        description,
        file,
        fileType,
        image,
        link,
        order,
        title,
        productIds,
        timelineId
    )
}