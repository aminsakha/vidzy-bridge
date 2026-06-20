package ir.kidzyland.story.util.deeplink

import android.net.Uri
import androidx.core.net.toUri

object DeepLinkParser {
    private const val REDIRECT_URL = "redirectUrl"
    private const val PRODUCT_ID = "productId"
    private const val ROUTE_STORIES = "stories"
    private const val ROUTE_DETAILS = "details"
    private const val ROUTE_PROFILE = "profile"
    private const val ROUTE_FAVES = "faves"
    private const val ROUTE_CATEGORY = "category"
    private const val ROUTE_CHALLENGES = "challenges"
    private const val INTERNAL_SCHEME = "parandeh"

    fun parse(link: String, dataUri: Uri): DeepLinkDestination {
        val redirectUrl = dataUri.getQueryParameter(REDIRECT_URL)?.takeIf { it.isNotBlank() }
        if (!dataUri.isInternalLink(redirectUrl)) return DeepLinkDestination.OpenBrowser(link)

        val routeUri = redirectUrl?.toUri() ?: dataUri

        val routeToken =
            routeUri.pathSegments.firstOrNull()
                ?: dataUri.toString().routeTokenFromHost()
                ?: return DeepLinkDestination.OpenBrowser(link)

        return when (routeToken.lowercase()) {
            ROUTE_STORIES -> parseStory(link, routeUri)
            ROUTE_DETAILS -> parseStoryDetails(link, routeUri)
            ROUTE_PROFILE -> DeepLinkDestination.EditProfile
            ROUTE_FAVES -> DeepLinkDestination.Favourites
            ROUTE_CATEGORY -> parseCategory(link, routeUri)
            ROUTE_CHALLENGES -> DeepLinkDestination.Challenges
            else -> DeepLinkDestination.OpenBrowser(link)
        }
    }

    private fun parseStory(link: String, routeUri: Uri): DeepLinkDestination =
        routeUri.getQueryParameter(PRODUCT_ID)?.toLongOrNull()?.let(DeepLinkDestination::PlayStory)
            ?: DeepLinkDestination.MalformedInternalLink(link)

    private fun parseStoryDetails(link: String, routeUri: Uri): DeepLinkDestination {
        val productId =
            routeUri.getQueryParameter(PRODUCT_ID)?.toLongOrNull()
                ?: routeUri.pathSegments.getOrNull(1)?.toLongOrNull()

        return productId?.let(DeepLinkDestination::StoryDetails)
            ?: DeepLinkDestination.MalformedInternalLink(link)
    }

    private fun parseCategory(link: String, routeUri: Uri): DeepLinkDestination {
        val categoryId =
            routeUri.pathSegments.getOrNull(1)?.toLongOrNull()
                ?: return DeepLinkDestination.MalformedInternalLink(link)

        return DeepLinkDestination.OpenCategory(
            categoryId = categoryId,
            title =
                routeUri.getQueryParameter("title") ?: routeUri.orderedQueryValues().getOrNull(0),
            imageHash =
                routeUri.getQueryParameter("imageHash")
                    ?: routeUri.orderedQueryValues().getOrNull(1),
        )
    }

    private fun String.routeTokenFromHost(): String? =
        listOf(
                ROUTE_STORIES,
                ROUTE_DETAILS,
                ROUTE_PROFILE,
                ROUTE_FAVES,
                ROUTE_CATEGORY,
                ROUTE_CHALLENGES,
            )
            .firstOrNull { contains(it, ignoreCase = true) }

    private fun Uri.isInternalLink(redirectUrl: String?): Boolean =
        redirectUrl != null ||
            scheme.equals(INTERNAL_SCHEME, ignoreCase = true) ||
            scheme.isNullOrBlank()

    private fun Uri.orderedQueryValues(): List<String> =
        encodedQuery
            ?.split("&")
            ?.mapNotNull { queryPart ->
                Uri.decode(queryPart.substringAfter("=", missingDelimiterValue = ""))
            }
            .orEmpty()
}
