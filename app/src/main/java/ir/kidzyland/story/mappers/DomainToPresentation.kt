package ir.kidzyland.story.mappers

import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.CampaignGuid
import ir.kidzyland.domain.models.Child
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DependentUser
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.Tag
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserStoryStatics
import ir.kidzyland.story.model.AvatarsModel
import ir.kidzyland.story.model.BannerModel
import ir.kidzyland.story.model.CampaignGuidModel
import ir.kidzyland.story.model.CollectionModel
import ir.kidzyland.story.model.DependentUserModel
import ir.kidzyland.story.model.GuestCreditModel
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.TagModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.model.UserStoryStaticsModel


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
 * Guest can play
 */

internal fun GuestCredit.toPresentation(): GuestCreditModel {
    return GuestCreditModel(
        canPlay = canPlay,
        listenedCount = listenedCount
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
        startDay,
        endDay,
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
            (imagesGalleryTimes as MutableList<String>).add(model.displayTime ?: "")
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
        downloadLink = downloadLink,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState,
        isRated = isRated,
        submitted = submitted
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

/**
 * Guid
 */
internal fun CampaignGuid.toPresentation(): CampaignGuidModel {
    return CampaignGuidModel(
        title,
        guidDescription,
        tagTreeId,
        tagTreeName,
        buttonTitle,
        link,
        isActive,
        goalCount,
    )
}

/**
 * UserStoryStatics
 */
internal fun UserStoryStatics.toPresentation(): UserStoryStaticsModel {
    return UserStoryStaticsModel(
        storyIds = storyIds,
        totalReadCount = totalReadCount
    )
}