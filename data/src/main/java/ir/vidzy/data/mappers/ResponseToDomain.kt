package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.ActiveSubscriptionItemDto
import ir.vidzy.data.model.response.ActivityInfoResponseDto
import ir.vidzy.data.model.response.ChallengeQuestionResponseDto
import ir.vidzy.data.model.response.ChallengeResponseDto
import ir.vidzy.data.model.response.CharacterItemResponseDto
import ir.vidzy.data.model.response.ChildLoginResponseDto
import ir.vidzy.data.model.response.FilmBannerItemResponseDto
import ir.vidzy.data.model.response.FormOptionDto
import ir.vidzy.data.model.response.GeneralSettingResponseDto
import ir.vidzy.data.model.response.HomeItemDto
import ir.vidzy.data.model.response.HomePageItemResponseDto
import ir.vidzy.data.model.response.HomePageListItemDto
import ir.vidzy.data.model.response.PromotionResponseDto
import ir.vidzy.data.model.response.SeasonItemResponseDto
import ir.vidzy.data.model.response.SerialItemResponseDto
import ir.vidzy.data.model.response.StreamAdsItemDto
import ir.vidzy.data.model.response.StreamItemResponseDto
import ir.vidzy.data.model.response.SubscriptionItemDto
import ir.vidzy.data.model.response.SubscriptionRequestItemDto
import ir.vidzy.data.model.response.TargetProductDto
import ir.vidzy.data.model.response.UpdateInfoResponseDto
import ir.vidzy.data.model.response.UsageSubscriptionStatusItemDto
import ir.vidzy.data.model.response.UserResponseDto
import ir.vidzy.data.model.response.VideoItemResponseDto
import ir.vidzy.data.model.response.VoucherItemDto
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.BannerType
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeDisplayType
import ir.vidzy.domain.model.ChallengeOption
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.ChallengeQuestionType
import ir.vidzy.domain.model.ChallengeVideo
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.StreamAds
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionDuration
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoSection
import ir.vidzy.domain.model.Voucher

/**
 * Profile
 */

internal fun ChildLoginResponseDto.toDomain(phoneNumber: String): User {
    return User(
        ssoId = ssoId.toLong(),
        username = username,
        name = name,
        avatar = image,
        age = age,
        gender = gender,
        userType = UserType.CHILD,
        isAuthorized = true,
        phoneNumber = phoneNumber,
        isCached = false
    )
}

internal fun UserResponseDto.toDomain(isCached: Boolean): User {
    return User(
        ssoId = ssoId,
        username = username,
        age = age,
        name = name,
        avatar = image,
        gender = gender,
        userType = UserType.CHILD,
        isAuthorized = authorized,
        isCached = isCached,
        phoneNumber = null
    )
}


/**
 * Serial, Season, Episode
 */
internal fun SerialItemResponseDto.toDomain(): Video {
    return Video(
        postId = postId,
        entityId = entityId,
        name = name,
        description = description,
        thumbnail = imageHash,
        ageRange = ageRange,
        type = ProductType.Serial,
        isFaved = false,
        videoHash = null,
        duration = null
    )
}

internal fun SeasonItemResponseDto.toDomain(): Season {
    return Season(
        postId = postId,
        entityId = entityId,
        name = name,
        description = description,
        price = price,
        thumbnail = imageHash,
        episodes = episodes?.map { it.toDomain() }
    )
}

internal fun VideoItemResponseDto.toDomain(): Video {
    val productType = when (cmsProductTypeUniqueId) {
        "serial" -> ProductType.Serial
        "season" -> ProductType.Season
        "episode" -> ProductType.Episode
        else -> ProductType.Film
    }
    return Video(
        postId = postId,
        entityId = entityId,
        type = productType,
        name = name,
        description = description,
        thumbnail = imageHash,
        isFaved = userPostInfo?.favorite ?: kotlin.run { false },
        videoHash = videoHash,
        ageRange = ageRange,
        duration = duration
    )
}

internal fun HomePageListItemDto.toDomain(): VideoSection {
    return VideoSection(
        title,
        items = videos?.map { it.toDomain() } ?: kotlin.run { arrayListOf() })
}

internal fun HomePageItemResponseDto.toDomain(): HomeSection {
    return HomeSection(
        title = persianTitle,
        englishTagName = englishTitle,
        categoryImageHash = categoryImageHash,
        items = homeItems?.map { it.toDomain() } ?: kotlin.run { arrayListOf() },
        type = when (englishTitle) {
            "mainPageBanners" -> HomeProductType.Banners
            "film_products" -> HomeProductType.Films
            "serial_products" -> HomeProductType.Serials
            "character_products" -> HomeProductType.Characters
            else -> HomeProductType.Others
        }
    )
}

internal fun HomeItemDto.toDomain(): HomeProduct {
    var productType: ProductType = ProductType.Banner
    if (!cmsProductTypeUniqueId.isNullOrBlank()) {
        productType = when (cmsProductTypeUniqueId) {
            "serial" -> ProductType.Serial
            "season" -> ProductType.Season
            "episode" -> ProductType.Episode
            else -> ProductType.Film
        }
    }

    return HomeProduct(
        entityId = entityId,
        type = productType,
        name = name,
        description = description,
        thumbnail = imageHash,
        isFaved = userPostInfo?.favorite ?: kotlin.run { false },
        videoHash = videoHash,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        ageRange = ageRange,
        postId = postId
    )
}


internal fun StreamItemResponseDto.toDomain(userToken: String, defaultQuality: String): Stream =
    Stream(
        userToken,
        videoHash,
        defaultQuality,
        link,
        advertisement?.toDomain()
    )

internal fun StreamAdsItemDto.toDomain(): StreamAds {
    return StreamAds(
        videoHash,
        link,
        isSkippable,
        actionLink,
        skipAfterInSeconds,
        duration,
        imageHash,
        name
    )
}

/**
 * Update App
 */

internal fun UpdateInfoResponseDto.toDomain(
    currentVersionCode: Int,
    isForceUpdate: Boolean,
    needForceLogout: Boolean
): UpdateInfo {
    val isUpdateReady = try {
        lastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        leastVersion.toInt() > currentVersionCode || isForceUpdate
    } catch (e: Exception) {
        false
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title, description, link, newFeatures, podBoxLink, needForceLogout = needForceLogout
    )
}

internal fun GeneralSettingResponseDto.toDomain(
    currentVersionCode: Int,
    isForceUpdate: Boolean,
    needForceLogout: Boolean
): UpdateInfo {
    val isUpdateReady = try {
        appSettings.lastVersion.toInt() > currentVersionCode
    } catch (e: Exception) {
        false
    }
    val isForce = try {
        appSettings.leastVersion.toInt() > currentVersionCode || isForceUpdate
    } catch (e: Exception) {
        false
    }

    return UpdateInfo(
        isUpdateReady = isUpdateReady,
        isForceUpdate = isForce,
        title, description, link, newFeatures, podBoxLink, needForceLogout = needForceLogout
    )
}

/**
 * Subscription
 */

internal fun SubscriptionItemDto.toDomain(): Subscription {

    val periodType: SubscriptionDuration = when (periodTypeCode) {
        "SUBSCRIPTION_PLAN_PERIOD_TYPE_DAILY" -> SubscriptionDuration.DAILY
        "SUBSCRIPTION_PLAN_PERIOD_TYPE_YEARLY" -> SubscriptionDuration.YEARLY
        else -> SubscriptionDuration.MONTHLY
    }

    val seconds: Long = periodCount.toLong() * when (periodType) {
        SubscriptionDuration.DAILY -> 24 * 3600
        SubscriptionDuration.MONTHLY -> 30 * 24 * 3600
        SubscriptionDuration.YEARLY -> 365 * 24 * 3600
    }

    return Subscription(
        id = id,
        productId = productId,
        periodType = periodType,
        periodCount, name, getPriceInToman(), taxRate, seconds - 1,
        cafeBazarProductId, myketProductId, imageHash, getBeforeDiscountPrice(getPriceInToman())
    )
}

internal fun SubscriptionRequestItemDto.toDomain(): SubscriptionRequest {
    val isActivated = status == "SUBSCRIPTION_CONFIRM" || plan.price == 0
    val seconds = (toDate - fromDate) / 1000
    return SubscriptionRequest(
        plan = plan.toDomain(),
        status = status,
        isActivated = isActivated,
        invoiceId = invoiceId,
        seconds = seconds,
        paymentURL = paymentGatewayURL
    )
}

internal fun VoucherItemDto.toDomain(): Voucher {
    return Voucher(
        active,
        hash,
        name,
        discountPercentage,
        ignoreSubscriptionPlans.map { item -> item.planProductId }.toMutableList()
    )
}

internal fun UsageSubscriptionStatusItemDto.toDomain(isEndDialogShowedBefore: Boolean): UsageSubscriptionStatus {
    return UsageSubscriptionStatus(
        isCandidForPurchase && !isEndDialogShowedBefore,
        isCandidForReserve
    )
}

internal fun ActiveSubscriptionItemDto.toDomain(): PurchasedSubscription {
    return PurchasedSubscription(
        isConfirm = status == "SUBSCRIPTION_CONFIRM",
        remained = remained,
        name = plan.name
    )
}

/**
 * Promotion
 */

internal fun PromotionResponseDto.toDomain(): Banner? {
    var promotionType = BannerType.IMAGE
    var hash: String? = null

    if (!imageHash.isNullOrBlank()) {
        promotionType = BannerType.IMAGE
        hash = imageHash
    }

    if (!gifHash.isNullOrBlank()) {
        promotionType = BannerType.GIF
        hash = gifHash
    }

    if (!videoHash.isNullOrBlank()) {
        promotionType = BannerType.VIDEO
        hash = videoHash
    }

    if (!jsonAnimationHash.isNullOrBlank()) {
        promotionType = BannerType.LOTTIE
        hash = jsonAnimationHash
    }

    if (hash.isNullOrBlank())
        return null

    return Banner(
        id = entityId,
        imageHash = hash,
        gifHash = gifHash,
        link = link,
        jsonAnimationHash = jsonAnimationHash,
        type = promotionType
    )

}

/**
 * character
 */
internal fun CharacterItemResponseDto.toDomain(): Character {
    return Character(title = title, image = image)
}

/**
 * Movies
 */

internal fun FilmBannerItemResponseDto.toDomain(): Banner {
    return Banner(
        id = entityId.toString(),
        imageHash = imageHash,
        gifHash = gifHash,
        link = link,
        jsonAnimationHash = jsonAnimationHash,
        type = BannerType.IMAGE
    )
}

/**
 * Activity info
 */

internal fun ActivityInfoResponseDto.toDomain(): ProductInfo {
    return ProductInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
}

/**
 * Challenge
 */
internal fun ChallengeResponseDto.toDomain(): Challenge = Challenge(
    entityId = entityId,
    name = name,
    termsAndConditions = termsAndConditions,
    fromDateTime = fromDateTime,
    toDateTime = toDateTime,
    winnersPageUrl = winnersPageUrl,
    backgroundImage = backgroundImage,
    winnersAnnouncementDateTime = winnersAnnouncementDateTime,
    prize = prize,
    challengeVideos = targetProducts.map { it.toDomain() },
    expired = expired,
    displayType = when (displayType) {
        "CLASSIC" -> ChallengeDisplayType.CLASSIC
        "CARD" -> ChallengeDisplayType.CARD
        else -> ChallengeDisplayType.CARD
    }
)

internal fun TargetProductDto.toDomain(): ChallengeVideo = ChallengeVideo(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)

internal fun ChallengeQuestionResponseDto.toDomain(): ChallengeQuestion = ChallengeQuestion(
    id = id,
    title = title,
    type = when (type) {
        "TEXT_BOX" -> ChallengeQuestionType.TEXT_BOX
        "TEXT_AREA" -> ChallengeQuestionType.TEXT_AREA
        "RADIO" -> ChallengeQuestionType.RADIO
        "CHECK_BOX" -> ChallengeQuestionType.CHECK_BOX
        "IMAGE_CHOICE" -> ChallengeQuestionType.IMAGE_CHOICE
        "FILE" -> ChallengeQuestionType.FILE
        else -> ChallengeQuestionType.NONE
    },
    imageUrl = config?.imageUrl,
    options = options?.map { it.toDomain() }
)

internal fun FormOptionDto.toDomain(): ChallengeOption = ChallengeOption(
    id = id,
    title = title,
    type = type,
    imageUrl = config?.imageUrl,
    maxFileSize = config?.maxFileSize,
    limitFileSize = config?.limitFileSize
)
