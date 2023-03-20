package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.domain.models.ProductType
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.User

internal fun UserEntity.toDomain(): User {
    return User(
        userId = id,
        ssoId = ssoId,
        token = token,
        username = username,
        nickName = nickName,
        firstName = firstName,
        lastName = lastName,
        picture = picture,
        age = age
    )
}

internal fun StoryEntity.toDomain(): SingleStory {
    return SingleStory(
        id = id,
        entityId = entityId,
        postId = null,
        imagesGallery = null,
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
        persianName = persianName,
        previewImage = previewImage,
        price = null,
        studio = null,
        summaryFile = null,
        text = null,
        type = ProductType.SingleStory,
        isFaved = isFaved ?: false,
        durationTime = null,
        category = category
    )
}
