package ir.vidzy.app.mappers

import ir.tonyodev.fetch2.Download
import ir.tonyodev.fetch2.Status
import ir.vidzy.app.model.ActivityInfoModel
import ir.vidzy.app.model.ChallengeModel
import ir.vidzy.app.model.ChallengeQuestionModel
import ir.vidzy.app.model.CharacterModel
import ir.vidzy.app.model.DownloadState
import ir.vidzy.app.model.FilmBannerModel
import ir.vidzy.app.model.FormOptionModel
import ir.vidzy.app.model.HomeGroupModel
import ir.vidzy.app.model.HomeModel
import ir.vidzy.app.model.PromotionModel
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
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeOption
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.ChallengeQuestionType
import ir.vidzy.domain.model.ChallengeVideo
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoSection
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
        ageRange = ageRange, duration = duration,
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
        duration = null,
        description = null,
        downloadState = state,
        downloadedBytes = downloaded,
        size = total,
        downloadLink = url,
        downloadId = extras.getString(DownloadForegroundService.DOWNLOAD_ID, "0").toInt(),
    )
}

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
        description = description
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
        null,
        downloadLink = null,
        description = null,
        downloadState = null,
        downloadedBytes = null,
        size = null,
        downloadId = null,
    )
}

fun VideoSection.toPresentation(): VideoGroupModel {
    return VideoGroupModel(
        title = title,
        items = items.map { it.toPresentation() }.toMutableList()
    )
}

fun HomeSection.toPresentation(): HomeGroupModel {
    return HomeGroupModel(
        title = title,
        englishTagName = englishTagName,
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
        cafeBazarProductId ?: "",
        myketProductId ?: "",
        productId, imageHash, beforeDiscountPrice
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

internal fun Banner.toPromotionModel(): PromotionModel {
    return PromotionModel(
        id = id,
        title = "",
        description = "",
        link = link,
        hash = imageHash,
        type = type
    )
}

/**
 * character
 */
internal fun Character.toPresentation(): CharacterModel {
    return CharacterModel(title = title, image = image)
}

internal fun Character.toHome(): HomeModel {
    return HomeModel(
        entityId = 1,
        postId = 1,
        type = ProductType.Character,
        title = title,
        image = image,
        videoHash = null,
        isFaved = false,
        jsonAnimationHash = null,
        link = null,
        gifHash = null,
        ageRange = 1,
        description = null
    )
}

internal fun HomeModel.toCharacter(): Character {
    return Character(title, image)
}

/**
 * Film
 */

internal fun Banner.toPresentation(): FilmBannerModel {
    return return FilmBannerModel(
        link = link ?: "",
        imageHash = imageHash,
        gifHash = gifHash,
        jsonAnimationHash = jsonAnimationHash
    )
}


/**
 * activity info
 */

internal fun ProductInfo.toPresentation(): ActivityInfoModel {
    return ActivityInfoModel(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}

internal fun ActivityInfoModel.toDomain(): ProductInfo {
    return ProductInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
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
    targetProducts = challengeVideos.map { it.toPresentation() },
    expired = expired,
    displayType = displayType
)

internal fun ChallengeVideo.toPresentation(): TargetProductModel = TargetProductModel(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)

internal fun TargetProductModel.toSlider(): CarouselItem = CarouselItem(
    imageUrl = RuntimeConfig.env.imageBaseUrl + imageHash,
    caption = entityId
)

internal fun ChallengeQuestion.toPresentation(): ChallengeQuestionModel =
    ChallengeQuestionModel(
        id = id,
        title = title,
        type = when (type) {
            ChallengeQuestionType.TEXT_BOX -> QuestionOptionModel.TextBox
            ChallengeQuestionType.TEXT_AREA -> QuestionOptionModel.TextArea
            ChallengeQuestionType.RADIO -> QuestionOptionModel.Radio
            ChallengeQuestionType.CHECK_BOX -> QuestionOptionModel.ChackBox
            ChallengeQuestionType.IMAGE_CHOICE -> QuestionOptionModel.ImageChoice
            else -> QuestionOptionModel.None
        },
        imageUrl = imageUrl,
        options = options?.map { it.toPresentation(type) }
    )

internal fun ChallengeOption.toPresentation(questionType: ChallengeQuestionType): FormOptionModel =
    FormOptionModel(
        id = id,
        title = title,
        type = when (questionType) {
            ChallengeQuestionType.TEXT_BOX -> QuestionOptionModel.TextBox
            ChallengeQuestionType.TEXT_AREA -> QuestionOptionModel.TextArea
            ChallengeQuestionType.RADIO -> QuestionOptionModel.Radio
            ChallengeQuestionType.CHECK_BOX -> QuestionOptionModel.ChackBox
            ChallengeQuestionType.IMAGE_CHOICE -> QuestionOptionModel.ImageChoice
            else -> QuestionOptionModel.None
        },
        imageUrl = imageUrl,
        maxFileSize = maxFileSize,
        limitFileSize = limitFileSize
    )
