package ir.vidzy.app.mappers

import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Status
import ir.vidzy.app.model.*
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.domain.model.*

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

fun Video.toPresentation(): VideoModel {
    return VideoModel(
        postId = postId,
        entityId = entityId,
        type = type,
        title = name,
        image = thumbnail,
        videoHash = videoHash,
        isFaved = isFaved,
        ageRange = ageRange, publishYear = publishYear, order = order, duration = duration,
        description = description,
        downloadId = null,
        size = null, downloadedBytes = null, downloadState = null, downloadLink = null
    )
}

fun Download.toPresentation(): VideoModel {
    val extras = this.extras
    val state = when (this.status) {
        Status.DOWNLOADING -> {
            DownloadState.IS_DOWNLOADING
        }

        Status.QUEUED -> {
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
    return VideoModel(
        postId = 0,
        entityId = extras.getString(DownloadForegroundService.ENTITY_ID, "1").toLong(),
        type = ProductType.Film,
        image = extras.getString(DownloadForegroundService.THUMBNAIL, ""),
        videoHash = extras.getString(DownloadForegroundService.VIDEO_HASH, ""),
        title = tag ?: "",
        isFaved = false,
        ageRange = null,
        publishYear = null,
        order = 0,
        duration = null,
        description = null,
        downloadState = state,
        downloadedBytes = downloaded,
        size = total,
        downloadLink = url,
        downloadId = extras.getString(DownloadForegroundService.DOWNLOAD_ID, "0").toInt(),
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
        isFaved = isFaved,
        ageRange,
        publishYear,
        order,
        null,
        downloadLink = null,
        description = null,
        downloadState = null,
        downloadedBytes = null,
        size = null,
        downloadId = null,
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
        items = items.map { it.toPresentation() }.toMutableList(),
        type = type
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
        productId, imageHash, beforeDiscountPrice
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
        myketProductId, imageHash, beforeDiscountPrice
    )
}

fun PurchaseHistory.toPresentation(): PurchaseHistoryModel {
    val purchaseStatus = when (status) {
        "SUBSCRIPTION_CONFIRM" -> "فعال"
        "SUBSCRIPTION_EXPIRED" -> "اتمام"
        else -> "نامشخص"
    }
    val isActive = when (status) {
        "SUBSCRIPTION_CONFIRM" -> true
        "SUBSCRIPTION_EXPIRED" -> false
        else -> null
    }
    return PurchaseHistoryModel(
        status = purchaseStatus,
        name = plan.name,
        fromDate = fromDate,
        toDate = toDate,
        priceBeforeCountToman = invoiceInfo?.totalAmountWithoutDiscount?.div(10),
        priceAfterCountToman = invoiceInfo?.totalAmount?.div(10),
        voucherHash = invoiceInfo?.voucherHash,
        paymentDate = invoiceInfo?.paymentDate,
        paymentBillNumber = invoiceInfo?.paymentBillNumber,
        parentSsoId = parentSsoId,
        isActive = isActive
    )
}

fun PurchasedSubscription.toPresentation(): PurchasedSubscriptionModel {
    return PurchasedSubscriptionModel(isConfirm, remained, name)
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

internal fun HomeModel.toCharacter(): Character {
    return Character(title, image)
}

/**
 * Film
 */

internal fun FilmBanner.toPresentation(): FilmBannerModel {
    return FilmBannerModel(imageHash, gifHash, jsonAnimationHash, link)
}


/**
 * activity info
 */

internal fun ActivityInfo.toPresentation(): ActivityInfoModel {
    return ActivityInfoModel(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}

internal fun ActivityInfoModel.toDomain(): ActivityInfo {
    return ActivityInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}
