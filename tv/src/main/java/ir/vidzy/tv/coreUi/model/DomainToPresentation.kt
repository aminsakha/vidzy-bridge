package ir.vidzy.tv.coreUi.model

import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.RemoteConfigInfo
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoSection
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import kotlinx.collections.immutable.toImmutableList

fun HomeProduct.toPresentation(): HomeModel {
    return HomeModel(
        postId = postId,
        entityId = entityId,
        type = type!!,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        isFaved = isFaved,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        ageRange = ageRange,
        description = description,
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
        isFaved = isFaved,
        ageRange = ageRange,
        null,
        offlineUrl = null,
        description = null,
        downloadId = null,
        size = 0,
        downloadedBytes = 0,
        downloadState = null,
        downloadLink = null,
        percentDownloaded = 0f,
    )
}

fun VideoSection.toPresentation(): VideoGroupModel {
    return VideoGroupModel(title = title, items = items.map { it.toPresentation() }.toMutableList())
}

fun HomeSection.toPresentation(): HomeGroupModel {
    return HomeGroupModel(
        title = title,
        categoryImageHash = categoryImageHash,
        items = items.map { it.toVideoItemModel() }.toImmutableList(),
        type = type,
        englishTagName = englishTagName,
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
        isFaved = isFaved,
        ageRange = ageRange,
        duration = duration,
        offlineUrl = "downloadLink",
        description = description,
        downloadId = downloadId,
        size = size,
        downloadedBytes = downloadedBytes,
        downloadState = downloadState?.toPresentation(),
        downloadLink = downloadLink,
        percentDownloaded = percentDownloaded,
    )
}

fun VideoModel.toDomain(): Video {
    return Video(
        postId = postId,
        entityId = entityId,
        type = type,
        name = title,
        description = description,
        thumbnail = image,
        isFaved = isFaved,
        videoHash = videoHash,
        ageRange = ageRange,
        duration = duration,
    )
}

internal fun Character.toHome(): HomeModel {
    return HomeModel(
        postId = 1,
        entityId = 1,
        type = ProductType.Character,
        title = title,
        image = image,
        videoHash = null,
        isFaved = false,
        jsonAnimationHash = null,
        link = null,
        gifHash = null,
        ageRange = 1,
        description = null,
    )
}

fun Season.toPresentation(): SeasonModel {
    return SeasonModel(
        id = entityId,
        title = name,
        image = thumbnail,
        episodes = episodes?.map { it.toPresentation() },
    )
}

internal fun ProductInfo.toPresentation(): ActivityInfoModel {
    return ActivityInfoModel(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}

/** Promotion */
internal fun Banner.toPresentation(): PromotionModel {
    return PromotionModel(
        id = id,
        title = "",
        description = "",
        link = link,
        hash = imageHash,
        type,
    )
}

internal fun HomeModel.toCharacter(): Character {
    return Character(title, image)
}

/** subscription */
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
        productId,
        imageHash,
        beforeDiscountPrice,
    )
}

/** login */
fun User.toPresentation(): UserModel {
    return UserModel(
        ssoId = ssoId,
        name = name,
        avatar = avatar,
        age = age,
        userType = userType,
        isAuthorized = isAuthorized,
        phoneNumber = phoneNumber,
    )
}

/** Update */
internal fun RemoteConfigInfo.toPresentation(): RemoteConfigInfoModel {
    return RemoteConfigInfoModel(
        isUpdateReady,
        isForceUpdate,
        title,
        description,
        link,
        newFeatures,
        podBoxLink.toString(),
    )
}
