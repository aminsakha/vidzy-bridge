package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.response.VerifyOtpForParentResponse
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.ImageGalleryModel
import ir.kidzyland.domain.models.ProductType
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserType
import ir.kidzyland.domain.models.toDownloadState

internal fun UserEntity.toDomain(isCached: Boolean): User {
    return User(
        ssoId = id,
        username = username,
        avatar = image,
        age = age,
        gender = gender,
        name = name,
        userType = if (isChild == true) UserType.CHILD else UserType.PARENT,
        isAuthorized = isAuthorized ?: false,
        phoneNumber = phoneNumber,
        isCached = isCached
    )
}

internal fun VerifyOtpForParentResponse.toEntity(mobileNumber: String?): UserEntity {
    return UserEntity(
        id = ssoId.toLong(),
        username = username,
        name = firstname + lastname,
        image = picture,
        age = 0,
        gender = 0,
        isAuthorized = false,
        isChild = false,
        phoneNumber = mobileNumber
    )
}

// TODO: must check later
internal fun StoryEntity.toDomain(): SingleStory {
    return SingleStory(
        id = id,
        entityId = entityId,
        postId = null,
        imagesGalleryModels = null,
        storyCollectionId = null,
        episode = null,
        tags = null,
        timelineId = null,
        hasSubscription = hasSubscription ?: false,
        audioFile = null,
        audioTitle = null,
        collectionPersianName = null,
        coverImage = coverImage,
        displayMode = null,
        englishName = null,
        narrators = narrators,
        aboutStory = null,
        author = null,
        editor = null,
        translator = null,
        illustrator = null,
        soundDesigner = null,
        persianName = persianName,
        previewImage = previewImage,
        price = null,
        studio = null,
        summaryFile = null,
        text = null,
        type = ProductType.SingleStory,
        isFaved = isFaved ?: false,
        durationTime = null,
        category = category,
        downloadState = DownloadState.IS_DOWNLOADING,
        isRated = false,
        submitted = false,
        rate = 0F,
        rateCount = 0
    )
}


// TODO: must check later
internal fun DownloadStoryEntity.toDomain(): SingleStory {

    var imagesGalleryModels: List<ImageGalleryModel>? = null
    imagesGalleryTimes?.let {
        imagesGalleryModels = mutableListOf()
        imagesGalleryTimes.forEachIndexed { index, time ->
            (imagesGalleryModels as MutableList<ImageGalleryModel>).add(
                ImageGalleryModel(
                    imagesGallery!![index],
                    imagesGalleryTimes[index]
                )
            )
        }
    }

    return SingleStory(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGalleryModels = imagesGallery,
        storyCollectionId = storyCollectionId,
        episode = episode,
        tags = null,
        timelineId = null,
        hasSubscription = hasSubscription ?: false,
        audioFile = audioFile,
        audioTitle = audioTitle,
        collectionPersianName = null,
        coverImage = coverImage,
        displayMode = displayMode,
        englishName = null,
        narrators = narrators,
        aboutStory = aboutStory,
        author = author,
        editor = author,
        translator = translator,
        illustrator = illustrator,
        soundDesigner = soundDesigner,
        persianName = persianName,
        previewImage = previewImage,
        price = null,
        studio = null,
        summaryFile = null,
        text = text,
        type = ProductType.SingleStory,
        isFaved = isFaved ?: false,
        durationTime = null,
        category = category,
        downloadLink = downloadLink,
        downloadState = downloadState.toDownloadState<DownloadState>(),
        downloadedBytes = downloadedBytes,
        size = size,
        isRated = false,
        submitted = submitted,
        rate = 0F,
        rateCount = 0
    )
}
