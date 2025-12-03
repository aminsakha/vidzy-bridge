package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.ActiveSubscriptionItemDto
import ir.vidzy.data.model.response.ActivityInfoResponseDto
import ir.vidzy.data.model.response.ChallengeQuestionResponseDto
import ir.vidzy.data.model.response.ChallengeResponseDto
import ir.vidzy.data.model.response.CharacterItemResponseDto
import ir.vidzy.data.model.response.ChildLoginResponseDto
import ir.vidzy.data.model.response.ConfigDto
import ir.vidzy.data.model.response.ConfirmOtpForParentResponseDto
import ir.vidzy.data.model.response.DownloadItemDto
import ir.vidzy.data.model.response.FilmBannerItemResponseDto
import ir.vidzy.data.model.response.FormOptionDto
import ir.vidzy.data.model.response.GeneralSettingResponseDto
import ir.vidzy.data.model.response.HomeItemDto
import ir.vidzy.data.model.response.HomePageItemResponseDto
import ir.vidzy.data.model.response.HomePageListItemDto
import ir.vidzy.data.model.response.InvoiceInfoResponseDto
import ir.vidzy.data.model.response.PromotionResponseDto
import ir.vidzy.data.model.response.PurchaseHistoryResponseDto
import ir.vidzy.data.model.response.PurchaseItemDto
import ir.vidzy.data.model.response.SeasonItemResponseDto
import ir.vidzy.data.model.response.SerialItemResponseDto
import ir.vidzy.data.model.response.SettingItemResponseDto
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
import ir.vidzy.domain.model.ActivityInfo
import ir.vidzy.domain.model.Challenge
import ir.vidzy.domain.model.ChallengeQuestion
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Config
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.FilmBanner
import ir.vidzy.domain.model.FormOption
import ir.vidzy.domain.model.Home
import ir.vidzy.domain.model.HomeGroup
import ir.vidzy.domain.model.HomeProductType
import ir.vidzy.domain.model.InvoiceInfo
import ir.vidzy.domain.model.PeriodType
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Promotion
import ir.vidzy.domain.model.PromotionType
import ir.vidzy.domain.model.Purchase
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.model.PurchasedSubscription
import ir.vidzy.domain.model.QuestionType
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.StreamAds
import ir.vidzy.domain.model.Subscription
import ir.vidzy.domain.model.SubscriptionRequest
import ir.vidzy.domain.model.TargetProduct
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserSetting
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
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

internal fun ConfirmOtpForParentResponseDto.toDomain(): ConfirmOtpForParent {
    return ConfirmOtpForParent(
        parentAccessToken = accessToken,
        parentRefreshToken = refreshToken,
        parentTokenId = idToken
    )
}


/**
 * Serial, Season, Episode
 */

internal fun SerialItemResponseDto.toDomain(): Serial {
    return Serial(
        postId = postId,
        entityId = entityId,
        name = name,
        description = description,
        price = price,
        thumbnail = imageHash,
        ageRange = ageRange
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
        price = price,
        thumbnail = imageHash,
        isFaved = userPostInfo?.favorite ?: kotlin.run { false },
        videoHash = videoHash, ageRange, publishYear, order, duration,
    )
}

internal fun HomePageListItemDto.toDomain(): VideoGroup {
    return VideoGroup(
        title,
        items = videos?.map { it.toDomain() } ?: kotlin.run { arrayListOf() })
}

internal fun HomePageItemResponseDto.toDomain(): HomeGroup {
    return HomeGroup(
        title,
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

internal fun HomeItemDto.toDomain(): Home {
    var productType: ProductType = ProductType.Banner
    if (!cmsProductTypeUniqueId.isNullOrBlank()) {
        productType = when (cmsProductTypeUniqueId) {
            "serial" -> ProductType.Serial
            "season" -> ProductType.Season
            "episode" -> ProductType.Episode
            else -> ProductType.Film
        }
    }

    return Home(
        postId = postId,
        entityId = entityId,
        type = productType,
        name = name,
        description = description,
        price = price,
        thumbnail = imageHash,
        isFaved = userPostInfo?.favorite ?: kotlin.run { false },
        videoHash = videoHash,
        jsonAnimationHash = jsonAnimationHash,
        link = link,
        gifHash = gifHash,
        order = order,
        ageRange = ageRange, publishYear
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

internal fun DownloadItemDto.toDomain(token: String): DownloadStream {
    return DownloadStream(progressiveLink, videoHash, size, token)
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

    val periodType: PeriodType = when (periodTypeCode) {
        "SUBSCRIPTION_PLAN_PERIOD_TYPE_DAILY" -> PeriodType.DAILY
        "SUBSCRIPTION_PLAN_PERIOD_TYPE_YEARLY" -> PeriodType.YEARLY
        else -> PeriodType.MONTHLY
    }

    val seconds: Long = periodCount.toLong() * when (periodType) {
        PeriodType.DAILY -> 24 * 3600
        PeriodType.MONTHLY -> 30 * 24 * 3600
        PeriodType.YEARLY -> 365 * 24 * 3600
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

internal fun PurchaseHistoryResponseDto.toDomain(): PurchaseHistory {
    return PurchaseHistory(
        id = id,
        status = status,
        plan = plan.toDomain(),
        fromDate = fromDate,
        toDate = toDate,
        invoiceInfo = invoiceInfo?.get(0)?.toDomain(), parentSsoId = parentSsoId
    )
}


internal fun PurchaseItemDto.toDomain(): Purchase {
    return Purchase(
        id,
        productId,
        periodTypeCode,
        periodCount,
        name,
        price,
        taxRate,
        cafeBazarProductId,
        myketProductId,
        imageHash,
        description
    )
}


internal fun InvoiceInfoResponseDto.toDomain(): InvoiceInfo {
    return InvoiceInfo(
        invoiceId,
        paymentBillNumber,
        paymentDate,
        totalAmount,
        payableAmount,
        totalAmountWithoutDiscount,
        payed,
        canceled,
        voucherHash,
        canceledDate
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

internal fun PromotionResponseDto.toDomain(): Promotion? {
    var promotionType = PromotionType.IMAGE
    var hash: String? = null

    if (!imageHash.isNullOrBlank()) {
        promotionType = PromotionType.IMAGE
        hash = imageHash
    }

    if (!gifHash.isNullOrBlank()) {
        promotionType = PromotionType.GIF
        hash = gifHash
    }

    if (!videoHash.isNullOrBlank()) {
        promotionType = PromotionType.VIDEO
        hash = videoHash
    }

    if (!jsonAnimationHash.isNullOrBlank()) {
        promotionType = PromotionType.LOTTIE
        hash = jsonAnimationHash
    }

    if (hash.isNullOrBlank())
        return null

    return Promotion(entityId, name, description, link, hash, promotionType)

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

internal fun FilmBannerItemResponseDto.toDomain(): FilmBanner {
    return FilmBanner(imageHash, gifHash, jsonAnimationHash, link)
}

/**
 * Setting
 */

internal fun SettingItemResponseDto.toDomain(): UserSetting {
    return UserSetting(
        inAppPresenceLimitationHourPerDay,
        enableSendSMS,
        periodTypeSendingSMS,
        password
    )
}

internal fun UserSetting.toData(): SettingItemResponseDto {
    return SettingItemResponseDto(
        inAppPresenceLimitationHourPerDay,
        enableSendSMS,
        periodTypeSendingSMS,
        password
    )
}

/**
 * Activity info
 */

internal fun ActivityInfoResponseDto.toDomain(): ActivityInfo {
    return ActivityInfo(disliked, entityId, liked, numOfDisLikes, numOfLikes, postId)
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
    targetProducts = targetProducts.map { it.toDomain() },
    expired = expired
)

internal fun TargetProductDto.toDomain(): TargetProduct = TargetProduct(
    entityId = entityId,
    name = name,
    imageHash = imageHash
)

internal fun ChallengeQuestionResponseDto.toDomain(): ChallengeQuestion = ChallengeQuestion(
    id = id,
    title = title,
    type = when (type) {
        "TEXT_BOX" -> QuestionType.TEXT_BOX
        "TEXT_AREA" -> QuestionType.TEXT_AREA
        "RADIO" -> QuestionType.RADIO
        "CHECK_BOX" -> QuestionType.CHECK_BOX
        "IMAGE_CHOICE" -> QuestionType.IMAGE_CHOICE
        "FILE" -> QuestionType.FILE
        else -> QuestionType.NONE
    },
    order = order,
    config = config?.toDomain(),
    options = options?.map { it.toDomain() }
)

internal fun ConfigDto.toDomain(): Config = Config(
    imageUrl = imageUrl,
    maxFileSize = maxFileSize,
    limitFileSize = limitFileSize,
    helper = helper
)

internal fun FormOptionDto.toDomain(): FormOption = FormOption(
    id = id,
    title = title,
    type = type,
    order = order,
    config = config?.toDomain()
)