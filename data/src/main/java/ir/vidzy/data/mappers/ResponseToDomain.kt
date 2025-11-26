package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.ActiveSubscriptionItem
import ir.vidzy.data.model.response.ActivityInfoResponse
import ir.vidzy.data.model.response.ChallengeQuestionDto
import ir.vidzy.data.model.response.ChallengeResponseDto
import ir.vidzy.data.model.response.CharacterItem
import ir.vidzy.data.model.response.ChildLoginResponse
import ir.vidzy.data.model.response.ConfigDto
import ir.vidzy.data.model.response.ConfirmOtpForParentResponse
import ir.vidzy.data.model.response.DownloadItem
import ir.vidzy.data.model.response.FilmBannerItem
import ir.vidzy.data.model.response.FormOptionDto
import ir.vidzy.data.model.response.GeneralSettingResponse
import ir.vidzy.data.model.response.HomeItem
import ir.vidzy.data.model.response.HomePageItem
import ir.vidzy.data.model.response.HomePageListItem
import ir.vidzy.data.model.response.InvoiceInfoResponse
import ir.vidzy.data.model.response.PromotionResponse
import ir.vidzy.data.model.response.PurchaseHistoryResponse
import ir.vidzy.data.model.response.PurchaseItem
import ir.vidzy.data.model.response.SeasonItem
import ir.vidzy.data.model.response.SerialItem
import ir.vidzy.data.model.response.SettingItem
import ir.vidzy.data.model.response.StreamAdsItem
import ir.vidzy.data.model.response.StreamItem
import ir.vidzy.data.model.response.SubscriptionItem
import ir.vidzy.data.model.response.SubscriptionRequestItem
import ir.vidzy.data.model.response.TargetProductDto
import ir.vidzy.data.model.response.UpdateInfoResponse
import ir.vidzy.data.model.response.UsageSubscriptionStatusItem
import ir.vidzy.data.model.response.UserResponse
import ir.vidzy.data.model.response.VideoItem
import ir.vidzy.data.model.response.VoucherItem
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

internal fun ChildLoginResponse.toDomain(phoneNumber: String): User {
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

internal fun UserResponse.toDomain(isCached: Boolean): User {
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

internal fun ConfirmOtpForParentResponse.toDomain(): ConfirmOtpForParent {
    return ConfirmOtpForParent(
        parentAccessToken = accessToken,
        parentRefreshToken = refreshToken,
        parentTokenId = idToken
    )
}


/**
 * Serial, Season, Episode
 */

internal fun SerialItem.toDomain(): Serial {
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

internal fun SeasonItem.toDomain(): Season {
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

internal fun VideoItem.toDomain(): Video {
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

internal fun HomePageListItem.toDomain(): VideoGroup {
    return VideoGroup(
        title,
        items = videos?.map { it.toDomain() } ?: kotlin.run { arrayListOf() })
}

internal fun HomePageItem.toDomain(): HomeGroup {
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

internal fun HomeItem.toDomain(): Home {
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


internal fun StreamItem.toDomain(userToken: String, defaultQuality: String): Stream =
    Stream(
        userToken,
        videoHash,
        defaultQuality,
        link,
        advertisement?.toDomain()
    )

internal fun StreamAdsItem.toDomain(): StreamAds {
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

internal fun DownloadItem.toDomain(token: String): DownloadStream {
    return DownloadStream(progressiveLink, videoHash, size, token)
}

/**
 * Update App
 */

internal fun UpdateInfoResponse.toDomain(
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

internal fun GeneralSettingResponse.toDomain(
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

internal fun SubscriptionItem.toDomain(): Subscription {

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

internal fun SubscriptionRequestItem.toDomain(): SubscriptionRequest {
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

internal fun VoucherItem.toDomain(): Voucher {
    return Voucher(
        active,
        hash,
        name,
        discountPercentage,
        ignoreSubscriptionPlans.map { item -> item.planProductId }.toMutableList()
    )
}

internal fun UsageSubscriptionStatusItem.toDomain(isEndDialogShowedBefore: Boolean): UsageSubscriptionStatus {
    return UsageSubscriptionStatus(
        isCandidForPurchase && !isEndDialogShowedBefore,
        isCandidForReserve
    )
}

internal fun PurchaseHistoryResponse.toDomain(): PurchaseHistory {
    return PurchaseHistory(
        id = id,
        status = status,
        plan = plan.toDomain(),
        fromDate = fromDate,
        toDate = toDate,
        invoiceInfo = invoiceInfo?.get(0)?.toDomain(), parentSsoId = parentSsoId
    )
}


internal fun PurchaseItem.toDomain(): Purchase {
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


internal fun InvoiceInfoResponse.toDomain(): InvoiceInfo {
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

internal fun ActiveSubscriptionItem.toDomain(): PurchasedSubscription {
    return PurchasedSubscription(
        isConfirm = status == "SUBSCRIPTION_CONFIRM",
        remained = remained,
        name = plan.name
    )
}

/**
 * Promotion
 */

internal fun PromotionResponse.toDomain(): Promotion? {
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
internal fun CharacterItem.toDomain(): Character {
    return Character(title = title, image = image)
}

/**
 * Movies
 */

internal fun FilmBannerItem.toDomain(): FilmBanner {
    return FilmBanner(imageHash, gifHash, jsonAnimationHash, link)
}

/**
 * Setting
 */

internal fun SettingItem.toDomain(): UserSetting {
    return UserSetting(
        inAppPresenceLimitationHourPerDay,
        enableSendSMS,
        periodTypeSendingSMS,
        password
    )
}

internal fun UserSetting.toData(): SettingItem {
    return SettingItem(
        inAppPresenceLimitationHourPerDay,
        enableSendSMS,
        periodTypeSendingSMS,
        password
    )
}

/**
 * Activity info
 */

internal fun ActivityInfoResponse.toDomain(): ActivityInfo {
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

internal fun ChallengeQuestionDto.toDomain(): ChallengeQuestion = ChallengeQuestion(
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