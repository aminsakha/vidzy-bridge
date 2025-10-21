package ir.kidzyland.story.mappers

import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SearchedStoryState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.models.User
import ir.kidzyland.story.model.BannerModel
import ir.kidzyland.story.model.SearchedStoryStateModel
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel


/**
 * User
 */
fun User.toPresentation(): UserModel {
    return UserModel(
        ssoId = ssoId,
        name = name,
        avatar = avatar,
        age = age,
        userType = userType,
        isAuthorized = isAuthorized,
        phoneNumber = phoneNumber
    )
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
        userChangedSliderTimerCount
    )
}

internal fun SingleStory.toPresentation(): StoryModel {

    var imagesGallery: List<String>? = null
    var imagesGalleryTimes: List<String>? = null

    imagesGalleryModels?.let {
        imagesGallery = mutableListOf()
        imagesGalleryTimes = mutableListOf()

        for (model in it) {
            (imagesGallery as MutableList<String>).add(model)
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
        submitted = submitted,
        rate = rate,
        rateCount = rateCount
    )
}

internal fun SearchedStoryState.toPresentation():SearchedStoryStateModel{
    return SearchedStoryStateModel(first, second.toPresentation())
}

/**
 * Tag Tree
 */
internal fun HomeTagTree.toPresentation(): TagTreeModel {
    return TagTreeModel(
        id,
        name,
        displayName,
        image,
        iconSquare,
        children?.map { it.toPresentation() },
        level,
        order,
    )
}

/**
 * Banner
 */
internal fun Banner.toPresentation(): BannerModel {
    return BannerModel(
        postId,
        entityId,
        description,
        file,
        fileType,
        image,
        link,
        order,
        title
    )
}