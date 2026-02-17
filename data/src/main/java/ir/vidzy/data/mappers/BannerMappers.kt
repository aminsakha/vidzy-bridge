package ir.vidzy.data.mappers

import ir.vidzy.data.model.entity.BannerEntity
import ir.vidzy.data.model.response.BannerItemDto
import ir.vidzy.domain.model.*

internal object BannerCategory {
    const val CHALLENGE = "challenge"
    const val PROMOTION = "promotion"
    const val HOMEPAGE = "homepage"
    const val SERIAL = "serial"
    const val FILM = "film"
}

internal fun String.toCanonicalBannerCategory(): String {
    val normalized = trim().lowercase()
    return when (normalized) {
        "challenge", -> BannerCategory.CHALLENGE
        "promotion", "promotions" -> BannerCategory.PROMOTION
        "homepage",
        "home-page",
         -> BannerCategory.HOMEPAGE
        "serial", "serials", "series" -> BannerCategory.SERIAL
        "film", "films", "movie", "movies" -> BannerCategory.FILM
        else -> normalized
    }
}

internal fun BannerItemDto.toEntity(): BannerEntity {
    val dtoBannerType = bannerType as String?
    val canonicalType = dtoBannerType?.toCanonicalBannerCategory()
    val dtoEntityId = entityId as Long?
    val dtoPostId = postId as Long?
    val idType = canonicalType ?: "unknown"

    return BannerEntity(
        id = "${idType}_${dtoEntityId ?: 0L}_${dtoPostId ?: 0L}",
        entityId = dtoEntityId,
        postId = dtoPostId,
        name = name as String?,
        description = description,
        orderValue = order as String?,
        bannerType = canonicalType,
        desktopImage = image as String?,
        mobileImage = mobileImage as String?,
        link = link as String?,
        jsonAnimation = jsonAnimation as String?,
        videoHash = videoHash as String?
    )
}

internal fun BannerEntity.toImageHash(): String? {
    return mobileImage?.takeIf { it.isNotBlank() } ?: desktopImage?.takeIf { it.isNotBlank() }
}

internal fun BannerEntity.toPromotionBanner(): Banner? {
    var bannerType = BannerType.IMAGE
    var hash = toImageHash()

    if (!videoHash.isNullOrBlank()) {
        bannerType = BannerType.VIDEO
        hash = videoHash
    }

    if (!jsonAnimation.isNullOrBlank()) {
        bannerType = BannerType.LOTTIE
        hash = jsonAnimation
    }

    if (hash.isNullOrBlank()) return null

    return Banner(
        id = entityId?.toString() ?: id,
        imageHash = hash,
        gifHash = null,
        jsonAnimationHash = jsonAnimation?.takeIf { it.isNotBlank() },
        link = link?.takeIf { it.isNotBlank() },
        type = bannerType
    )
}

internal fun BannerEntity.toFilmBanner(): Banner? {
    val imageHash = toImageHash() ?: return null
    return Banner(
        id = entityId?.toString() ?: id,
        imageHash = imageHash,
        gifHash = null,
        jsonAnimationHash = jsonAnimation?.takeIf { it.isNotBlank() },
        link = link?.takeIf { it.isNotBlank() },
        type = BannerType.IMAGE
    )
}

internal fun BannerEntity.toHomeBannerProduct(): HomeProduct? {
    val imageHash = toImageHash() ?: return null
    return HomeProduct(
        entityId = entityId ?: 0L,
        postId = postId ?: 0L,
        type = ProductType.Banner,
        name = name.orEmpty(),
        description = description,
        thumbnail = imageHash,
        isFaved = false,
        videoHash = videoHash?.takeIf { it.isNotBlank() },
        jsonAnimationHash = jsonAnimation?.takeIf { it.isNotBlank() },
        link = link?.takeIf { it.isNotBlank() },
        gifHash = null,
        ageRange = null
    )
}
