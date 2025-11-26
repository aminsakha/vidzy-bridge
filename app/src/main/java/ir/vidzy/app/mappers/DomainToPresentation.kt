package ir.vidzy.app.mappers

import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Status
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.model.ActivityInfoModel
import ir.vidzy.app.model.ChallengeModel
import ir.vidzy.app.model.ChallengeQuestionModel
import ir.vidzy.app.model.CharacterModel
import ir.vidzy.app.model.ConfigModel
import ir.vidzy.app.model.DownloadState
import ir.vidzy.app.model.FilmBannerModel
import ir.vidzy.app.model.FormOptionModel
import ir.vidzy.app.model.HomeGroupModel
import ir.vidzy.app.model.HomeModel
import ir.vidzy.app.model.PromotionModel
import ir.vidzy.app.model.PurchaseHistoryModel
import ir.vidzy.app.model.PurchasedSubscriptionModel
import ir.vidzy.app.model.QuestionOptionModel
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.SerialModel
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.model.TargetProductModel
import ir.vidzy.app.model.UpdateInfoModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.model.VideoGroupModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.domain.model.ActivityInfo
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Config
import ir.vidzy.domain.model.FilmBanner
import ir.vidzy.domain.model.FormOption
import ir.vidzy.domain.model.Home
import ir.vidzy.domain.model.HomeGroup
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Promotion
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.QuestionType
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.TargetProduct
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import org.imaginativeworld.whynotimagecarousel.model.CarouselItem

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

internal fun TargetProductModel.toSlider(): CarouselItem = CarouselItem(
    imageUrl = BuildConfig.IMAGE_BASE_URL + imageHash,
    caption = entityId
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
        else -> QuestionOptionModel.None
    },
    order = order,
    config = config?.toPresentation(),
    options = options?.map { it.toPresentation(type) }
)

internal fun Config.toPresentation(): ConfigModel = ConfigModel(
    imageUrl = imageUrl,
    maxFileSize = maxFileSize,
    limitFileSize = limitFileSize,
    helper = helper
)

internal fun FormOption.toPresentation(questionType: QuestionType): FormOptionModel =
    FormOptionModel(
    id = id,
    title = title,
    type = when (questionType) {
        QuestionType.TEXT_BOX -> QuestionOptionModel.TextBox
        QuestionType.TEXT_AREA -> QuestionOptionModel.TextArea
        QuestionType.RADIO -> QuestionOptionModel.Radio
        QuestionType.CHECK_BOX -> QuestionOptionModel.ChackBox
        QuestionType.IMAGE_CHOICE -> QuestionOptionModel.ImageChoice
        else -> QuestionOptionModel.None
    },
    order = order,
        config = config?.toPresentation()
)