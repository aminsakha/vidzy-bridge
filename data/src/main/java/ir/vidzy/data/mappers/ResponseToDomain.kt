package ir.vidzy.data.mappers

import ir.vidzy.data.model.response.*
import ir.vidzy.domain.model.*

/**
 * Profile
 */

internal fun ConfirmOTPResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        avatar = null,
        age = 1
    )
}

internal fun CreateChildResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        avatar = null,
        age = 1
    )
}


internal fun ChildLoginResponse.toDomain(): User {
    return User(
        userId = userId,
        token = accessToken,
        username = username,
        nickName = null,
        firstName = null,
        lastName = null,
        avatar = null,
        age = 1
    )
}

internal fun DependentUsersResponse.toDomain(): DependentUser {
    return DependentUser(
        ssoId = ssoId,
        username = username,
        active = active,
        avatar = avatar,
        nickname = nickname,
        privateInfo = privateInfo,
        userId = userId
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
 * Avatar
 */

internal fun AvatarCat.toDomain(): AvatarCategory {
    return AvatarCategory(
        name = packageName,
        imageHash = avatars[0].picture,
        avatars = avatars.map { it.toDomain() })
}

internal fun AvatarItem.toDomain(): Avatar {
    return Avatar(imageHash = picture)
}


/**
 * Serial, Season, Episode
 */

internal fun SerialItem.toDomain(hasSubscription: Boolean): Serial {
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
        downloadState = null,
        null, null,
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

internal fun StreamStateItem.toDomain(): StreamState {
    val streamType: StreamType =
        if (this.streamType == "HLS") StreamType.HLS else StreamType.MPEG_DASH
    return StreamState(streamType, quality, segmentStatus)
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
        status = status,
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
 * Comment
 */

internal fun CommentResponse.toDomain(): Comment {
    return Comment(
        id,
        text,
        timestamp,
        confirmed,
        numOfLikes,
        numOfComments,
        numOfDislikes,
        liked,
        disliked,
        user = user.toDomain()
    )
}


internal fun UserCommentResponse.toDomain(): UserComment {
    return UserComment(id, ssoId, name, profileImage)
}

/**
 * Activity info
 */

internal fun ActivityInfoResponse.toDomain(): ActivityInfo {
    return ActivityInfo(
        disliked,
        entityId,
        favorite,
        liked,
        numOfComments,
        numOfDisLikes,
        numOfFavorites,
        numOfLikes,
        numOfSaved,
        numOfShare,
        postId,
        saved
    )
}
