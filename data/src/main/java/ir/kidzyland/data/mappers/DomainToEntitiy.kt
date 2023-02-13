package ir.kidzyland.data.mappers

import ir.kidzyland.data.models.entity.StoryEntity
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.UserMetaData

internal fun User.toEntity(): UserEntity {
    return UserEntity(
        id = userId,
        ssoId = ssoId,
        token = token,
        username = username,
        firstName = firstName,
        lastName = lastName,
        nickName = nickName,
        picture = picture,
        age = age ?: 0
    )
}

internal fun SingleStory.toEntity(category : String): StoryEntity {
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