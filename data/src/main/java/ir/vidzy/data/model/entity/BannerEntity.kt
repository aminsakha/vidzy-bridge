package ir.vidzy.data.model.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.model.BannerType
import ir.vidzy.domain.model.ChallengeBanner
import ir.vidzy.domain.model.HomeProduct
import ir.vidzy.domain.model.ProductType

@Entity(
    tableName = "BannerEntity",
    indices =
        [
            Index(
                value = ["bannerType", "orderValue"],
                name = "index_BannerEntity_bannerType_orderValue",
            )
        ],
)
data class BannerEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "entityId") val entityId: Long? = null,
    @ColumnInfo(name = "postId") val postId: Long? = null,
    @ColumnInfo(name = "name") val name: String? = null,
    @ColumnInfo(name = "description") val description: String? = null,
    @ColumnInfo(name = "orderValue") val orderValue: String? = null,
    @ColumnInfo(name = "bannerType") val bannerType: String? = null,
    @ColumnInfo(name = "desktopImage") val desktopImage: String? = null,
    @ColumnInfo(name = "mobileImage") val mobileImage: String? = null,
    @ColumnInfo(name = "link") val link: String? = null,
    @ColumnInfo(name = "jsonAnimation") val jsonAnimation: String? = null,
    @ColumnInfo(name = "videoHash") val videoHash: String? = null,
)

internal object BannerCategory {
    const val CHALLENGE = "challenge"
    const val PROMOTION = "promotion"
    const val HOMEPAGE = "home-page"
    const val SERIAL = "serial"
    const val FILM = "film"
}

internal fun BannerEntity.toImageHash(): String? {
    return mobileImage?.takeIf { it.isNotBlank() } ?: desktopImage?.takeIf { it.isNotBlank() }
}

internal fun BannerEntity.toChallengeBanner(): ChallengeBanner? {
    val imageHash = toImageHash()
    val jsonAnimationHash = jsonAnimation?.takeIf { it.isNotBlank() }
    if (imageHash.isNullOrBlank() && jsonAnimationHash.isNullOrBlank()) return null

    return ChallengeBanner(imageHash = imageHash, jsonAnimationHash = jsonAnimationHash)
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
        type = bannerType,
        desktopCover = desktopImage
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
        type = BannerType.IMAGE,
        desktopCover = desktopImage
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
        ageRange = null,
        desktopCover = desktopImage
    )
}
