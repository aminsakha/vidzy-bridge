@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package ir.kidzyland.story.mappers

import androidx.media3.common.C
import androidx.media3.exoplayer.offline.Download
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Challenge
import ir.kidzyland.domain.models.ChallengeQuestion
import ir.kidzyland.domain.models.Config
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.FormOption
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.QuestionType
import ir.kidzyland.domain.models.SearchedStoryState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.TargetProduct
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.models.User
import ir.kidzyland.story.model.BannerModel
import ir.kidzyland.story.model.ChallengeModel
import ir.kidzyland.story.model.ChallengeQuestionModel
import ir.kidzyland.story.model.ConfigModel
import ir.kidzyland.story.model.FormOptionModel
import ir.kidzyland.story.model.QuestionOptionModel
import ir.kidzyland.story.model.SearchedStoryStateModel
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.model.TargetProductModel
import ir.kidzyland.story.model.UpdateInfoModel
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.downloader.DownloadMetadata
import ir.kidzyland.story.util.downloader.getEntityId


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

internal fun Download.toStoryModel(): StoryModel {
    val metadata = DownloadMetadata.from(this.request.data)
    val state = when (this.state) {
        Download.STATE_DOWNLOADING, Download.STATE_QUEUED, Download.STATE_RESTARTING -> {
            DownloadState.IS_DOWNLOADING
        }

        Download.STATE_COMPLETED -> {
            DownloadState.DOWNLOAD_COMPLETED
        }

        Download.STATE_STOPPED -> {
            DownloadState.IS_PAUSED
        }

        Download.STATE_FAILED -> {
            DownloadState.HAS_ERROR
        }

        else -> {
            DownloadState.IS_PAUSED
        }
    }

    val totalSize =
        if (this.contentLength == C.LENGTH_UNSET.toLong()) 0L else this.contentLength

    return StoryModel(
        id = 0L,
        entityId = metadata?.entityId ?: getEntityId(),
        postId = null,
        imagesGallery = listOf(),
        imagesGalleryTimes = listOf(),
        storyCollectionId = null,
        tags = listOf(),
        timelineId = null,
        hasSubscription = false,
        audioFile = metadata?.audioHash ?: "",
        audioTitle = null,
        collectionPersianName = null,
        coverImage = metadata?.thumbnail ?: "",
        displayMode = null,
        englishName = null,
        narrators = null,
        aboutStory = null,
        author = null,
        editor = null,
        translator = null,
        illustrator = null,
        soundDesigner = null,
        persianName = metadata?.title,
        previewImage = metadata?.thumbnail ?: "",
        price = null,
        studio = null,
        summaryFile = null,
        text = null,
        isFaved = false,
        durationTime = null,
        category = null,
        episode = null,
        size = totalSize,
        downloadLink = request.uri.toString(),
        downloadedBytes = bytesDownloaded,
        downloadState = state,
        nightMode = false,
        isRated = false,
        submitted = metadata?.submitted ?: false,
        rate = 0f,
        rateCount = 0,
        downloadId = null
    )
}

/**
 * challenge
 */
internal fun Challenge.toPresentation(): ChallengeModel = ChallengeModel(
    entityId = entityId,
    name = name,
    termsAndConditions = termsAndConditions,
    fromDateTime = fromDateTime,
    toDateTime = toDateTime,
    winnersPageUrl = winnersPageUrl,
    backgroundImage = backgroundImage,
    winnersAnnouncementDateTime = winnersAnnouncementDateTime,
    prize = prize,
    targetProducts = targetProducts.map { it.toPresentation() },
    expired = expired
)

internal fun TargetProduct.toPresentation(): TargetProductModel = TargetProductModel(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionModel = ChallengeQuestionModel(
    id = id,
    title = title,
    type = when (type) {
        QuestionType.TEXT_BOX -> QuestionOptionModel.TextBox
        QuestionType.TEXT_AREA -> QuestionOptionModel.TextArea
        QuestionType.RADIO -> QuestionOptionModel.Radio
        QuestionType.CHECK_BOX -> QuestionOptionModel.ChackBox
        QuestionType.IMAGE_CHOICE -> QuestionOptionModel.ImageChoice
        QuestionType.FILE -> QuestionOptionModel.File
        else -> QuestionOptionModel.None
    },
    order = order,
    config = config?.toPresentation(),
    options = options?.map { it.toPresentation(type, id) }
)

internal fun Config.toPresentation(): ConfigModel = ConfigModel(
    imageUrl = imageUrl,
    maxFileSize = maxFileSize,
    limitFileSize = limitFileSize,
    helper = helper
)

internal fun FormOption.toPresentation(
    questionType: QuestionType,
    questionId: Long
): FormOptionModel =
    FormOptionModel(
        id = id,
        title = title,
        type = when (questionType) {
            QuestionType.TEXT_BOX -> QuestionOptionModel.TextBox
            QuestionType.TEXT_AREA -> QuestionOptionModel.TextArea
            QuestionType.RADIO -> QuestionOptionModel.Radio
            QuestionType.CHECK_BOX -> QuestionOptionModel.ChackBox
            QuestionType.IMAGE_CHOICE -> QuestionOptionModel.ImageChoice
            QuestionType.FILE -> QuestionOptionModel.File
            else -> QuestionOptionModel.None
        },
        order = order,
        config = config?.toPresentation(),
        questionId = id
    )
