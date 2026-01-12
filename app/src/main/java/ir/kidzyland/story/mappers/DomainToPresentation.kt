package ir.kidzyland.story.mappers

import android.util.Log
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Status
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.DownloadState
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
import ir.kidzyland.story.util.downloader.DownloadForegroundService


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
        userChangedSliderTimerCount
    )
}

internal fun SingleStory.toPresentation(): StoryModel {
    val imagesGallery = imagesGalleryModels?.toList()
    val galleryTimes = imagesGalleryTimes?.toList()

    return StoryModel(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGallery = imagesGallery,
        imagesGalleryTimes = galleryTimes,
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
        name ?: "", // Provide a default empty string for nullable fields
        displayName ?: "",
        image ?: "",
        iconSquare ?: "",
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
        title,
        openWithWebView
    )
}

internal fun Download.toPresentation(): StoryModel {
    val extras = this.extras
    val state = when (this.status) {
        Status.DOWNLOADING, Status.QUEUED -> {
            DownloadState.IS_DOWNLOADING
        }

        Status.COMPLETED -> {
            DownloadState.DOWNLOAD_COMPLETED
        }

        Status.PAUSED -> {
            DownloadState.IS_PAUSED
        }

        Status.FAILED -> {
            DownloadState.HAS_ERROR
        }

        else -> {
            DownloadState.IS_PAUSED
        }
    }

    return StoryModel(
        id = 0L,
        entityId = extras.getString(DownloadForegroundService.ENTITY_ID, "1").toLong(),
        postId = null,
        imagesGallery = listOf(),
        imagesGalleryTimes = listOf(),
        storyCollectionId = null,
        tags = listOf(),
        timelineId = null,
        hasSubscription = false,
        audioFile = extras.getString(DownloadForegroundService.STORY_HASH, ""),
        audioTitle = null,
        collectionPersianName = null,
        coverImage = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
        displayMode = null,
        englishName = null,
        narrators = null,
        aboutStory = null,
        author = null,
        editor = null,
        translator = null,
        illustrator = null,
        soundDesigner = null,
        persianName = tag,
        previewImage = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
        price = null,
        studio = null,
        summaryFile = null,
        text = null,
        isFaved = false,
        durationTime = null,
        category = null,
        episode = null,
        size = total,
        downloadLink = url,
        downloadedBytes = downloaded,
        downloadState = state,
        nightMode = false,
        isRated = false,
        submitted = false,
        rate = 0f,
        rateCount = 0,
        downloadId = extras.getString(DownloadForegroundService.DOWNLOAD_ID, "0").toInt()
    )

}
