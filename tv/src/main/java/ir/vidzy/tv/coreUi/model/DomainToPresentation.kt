package ir.vidzy.tv.coreUi.model

import ir.vidzy.domain.model.ActivityInfo
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Home
import ir.vidzy.domain.model.HomeGroup
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Promotion
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import kotlinx.collections.immutable.toImmutableList

fun Home.toPresentation(): HomeModel {
    return HomeModel(
        postId = postId,
        entityId = entityId,
        type = type!!,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        price = price,
        isFaved = isFaved,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        order = order,
        ageRange = ageRange, publishYear = publishYear, description = description
    )
}

fun HomeModel.toVideoModel(): VideoModel {
    return VideoModel(
        entityId = entityId,
        postId = postId,
        type = type,
        title = title,
        image = image,
        videoHash = videoHash,
        price = price,
        isFaved = isFaved,
        ageRange, publishYear, order, null,
        offlineUrl = null, description = null
    )
}

fun VideoGroup.toPresentation(): VideoGroupModel {
    return VideoGroupModel(
        title = title,
        items = items.map { it.toPresentation() }.toMutableList()
    )
}

fun HomeGroup.toPresentation(): HomeGroupModel {
    return HomeGroupModel(
        title = title,
        categoryImageHash = categoryImageHash,
        items = items.map { it.toVideoItemModel() }.toImmutableList(),
        type = type,
        englishTagName = englishTagName
    )
}

fun Video.toPresentation(): VideoModel {
    return VideoModel(
        postId = postId,
        entityId = entityId,
        type = type,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        price = price,
        isFaved = isFaved,
        ageRange = ageRange, publishYear = publishYear, order = order, duration = duration,
        offlineUrl = "downloadLink",
        description = description,
        downloadId = null
    )
}

fun VideoModel.toDomain(
): Video {
    return Video(
        postId = postId,
        entityId = entityId,
        type = type,
        name = title,
        description = description,
        price = price,
        thumbnail = image,
        isFaved = isFaved,
        videoHash = videoHash,
        ageRange = ageRange,
        publishYear = publishYear,
        order = order,
        duration = duration
    )
}

internal fun Character.toHome(): HomeModel {
    return HomeModel(
        1,
        1,
        ProductType.Character,
        this.title,
        image,
        null,
        0,
        false,
        null,
        null,
        null,
        1,
        null,
        null, null
    )
}

fun Serial.toPresentation(): SerialModel {
    return SerialModel(
        id = entityId,
        name = name,
        image = thumbnail,
        ageRange = ageRange
    )
}

fun Season.toPresentation(): SeasonModel {
    return SeasonModel(
        id = entityId,
        title = name,
        image = thumbnail,
        episodes = episodes?.map { it.toPresentation() }
    )
}

internal fun ActivityInfo.toPresentation(): ActivityInfoModel {
    return ActivityInfoModel(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}


/**
 * Promotion
 */

internal fun Promotion.toPresentation(): PromotionModel {
    return PromotionModel(id, title, description, link, hash, type)


}

internal fun HomeModel.toCharacter(): Character {
    return Character(title, image)
}

/**
 * subscription
 */

internal fun Subscription.toPresentation(): SubscriptionModel {
    return SubscriptionModel(
        id,
        periodType,
        periodCount,
        name,
        price,
        taxRate,
        seconds,
        cafeBazarProductId ?: "",
        myketProductId ?: "",
        productId, imageHash, beforeDiscountPrice
    )
}

/**
 * login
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
        podBoxLink.toString()
    )
}

fun AvatarCategory.toPresentation(): AvatarsModel {
    return AvatarsModel(
        categoryName = name,
        categoryIcon = imageHash,
        categoryAvatars = avatars.map { it.toPresentation() }.toMutableList()
    )
}

fun Avatar.toPresentation(): String {
    return this.imageHash
}
