package ir.kidzyland.data.models.response

import ir.kidzyland.data.models.response.challenge.toImageUrl
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import java.net.URI
import java.net.URISyntaxException

data class BannerDTO(
    val entityId: Long?,
    val name: String?,
    val bannerType: String?,
    val imageHash: String?,
    val link: String?,
)

internal fun BannerDTO.toDomain(imageBaseUrl: String): Banner? {
    val type = when (bannerType?.trim()) {
        "home-page" -> BannerType.HomePage
        "interactive-story" -> BannerType.InteractiveStory
        "challenge" -> BannerType.Challenge
        else -> return null
    }
    return Banner(
        entityId = entityId ?: return null,
        name = name.orEmpty(),
        type = type,
        imageUrl = imageHash?.trim().toImageUrl(imageBaseUrl) ?: return null,
        link = link?.trim()?.toWebLink(),
    )
}

private fun String.toWebLink(): String? {
    val uri = try {
        URI(this)
    } catch (_: URISyntaxException) {
        return null
    }
    val isWeb = uri.scheme.equals("https", ignoreCase = true) ||
        uri.scheme.equals("http", ignoreCase = true)
    return uri.takeIf { isWeb && it.host != null && it.rawUserInfo == null }?.toASCIIString()
}
