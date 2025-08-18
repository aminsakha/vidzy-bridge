package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.DownloadStoryEntity
import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserType
import ir.kidzyland.domain.models.toInt

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = ssoId,
        username = username,
        name = name,
        age = age ?: 0,
        gender = gender?:0,
        image = avatar,
        isAuthorized = isAuthorized,
        isChild = userType == UserType.CHILD,
        phoneNumber = phoneNumber
    )
}

internal fun SingleStory.toEntity(category: String): StoryEntity {
    return StoryEntity(
        id = id,
        entityId = entityId,
        hasSubscription = hasSubscription,
        audioTitle = audioTitle,
        coverImage = coverImage,
        narrators = narrators,
        persianName = persianName,
        previewImage = previewImage,
        isFaved = isFaved,
        category = category
    )
}

internal fun SingleStory.toDownloadEntity(): DownloadStoryEntity {

    var imagesGallery: List<String>? = null
    var imagesGalleryTimes: List<String>? = null

    imagesGalleryModels?.let {
        imagesGallery = mutableListOf()
        imagesGalleryTimes = mutableListOf()

        for (model in imagesGalleryModels!!) {
            (imagesGallery as MutableList<String>).add(model)
        }
    }

    return DownloadStoryEntity(
        id = id,
        entityId = entityId,
        postId = postId,
        imagesGallery = imagesGallery,
        imagesGalleryTimes = imagesGalleryTimes,
        hasSubscription = hasSubscription,
        audioTitle = audioTitle,
        audioFile = audioFile,
        coverImage = coverImage,
        displayMode = displayMode,
        storyCollectionId = storyCollectionId,
        narrators = narrators,
        aboutStory = aboutStory,
        author = author,
        editor = editor,
        translator = translator,
        illustrator = illustrator,
        soundDesigner = soundDesigner,
        persianName = persianName,
        previewImage = previewImage,
        isFaved = isFaved,
        category = category,
        text = text,
        episode = episode,
        size = size,
        downloadLink = downloadLink,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState!!.toInt(),
        submitted = submitted
    )
}