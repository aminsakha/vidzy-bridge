package ir.vidzy.app.mappers

import ir.vidzy.app.model.*
import ir.vidzy.data.model.response.CharacterItem
import ir.vidzy.domain.model.*

/**
 * User
 */
fun User.toPresentation(): UserModel {
    return UserModel(
        userId = userId,
        fullName = getDisplayName(),
        avatar = avatar,
        age = age
    )
}

fun DependentUser.toPresentation(): DependentUserModel {
    return DependentUserModel(
        ssoId = ssoId,
        username = username,
        active = active,
        avatar = avatar,
        nickname = nickname,
        privateInfo = privateInfo,
        userId = userId
    )
}

/**
 * Avatars
 */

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

/**
 * Serial
 */
fun Serial.toPresentation(): SerialModel {
    return SerialModel(
        id = entityId,
        name = name,
        image = thumbnail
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

fun Video.toPresentation(): VideoModel {
    return VideoModel(
        postId = postId,
        entityId = entityId,
        type = type,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        price = price,
        hasSubscription = hasSubscription,
        isFaved = isFaved,
        ageRange = ageRange, publishYear = publishYear, order = order
    )
}

fun Home.toPresentation(): HomeModel {
    return HomeModel(
        postId = postId,
        entityId = entityId,
        type = type!!,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        price = price,
        hasSubscription = hasSubscription,
        isFaved = isFaved,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        order = order,
        ageRange = ageRange, publishYear = publishYear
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
        hasSubscription = hasSubscription,
        isFaved = isFaved,
        ageRange, publishYear, order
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
        items = items.map { it.toPresentation() }.toMutableList(),
        type = if (items.isNotEmpty()) items[0].type!! else ProductType.Film
    )
}

/**
 * Subscription plans
 */

fun Subscription.toPresentation(): SubscriptionModel {
    return SubscriptionModel(
        id,
        periodType,
        periodCount,
        name,
        price,
        taxRate,
        seconds,
        cafeBazarProductId,
        myketProductId,
        productId
    )
}

fun SubscriptionModel.toDomain(): Subscription {
    return Subscription(
        id,
        productId,
        periodType,
        periodCount,
        name,
        price,
        taxRate,
        seconds,
        cafeBazarProductId,
        myketProductId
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

/**
 * Promotion
 */

internal fun Promotion.toPresentation(): PromotionModel {
    return PromotionModel(id, title, description, link, hash, type)


}

/**
 * character
 */
internal fun Character.toPresentation(): CharacterModel {
    return CharacterModel(title = title, image = image)
}

/**
 * Film
 */

internal fun FilmBanner.toPresentation(): FilmBannerModel {
    return FilmBannerModel(entityId, postId, imageHash, gifHash, jsonAnimationHash, link, order)
}

internal fun Film.toPresentation(): FilmModel {
    return FilmModel(
        postId,
        entityId,
        type,
        name,
        description,
        price,
        hasSubscription,
        thumbnail,
        isFaved,
        ageRange,
        publishYear,
        order
    )
}
