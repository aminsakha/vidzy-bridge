package ir.kidzyland.story.util.deeplink

import android.net.Uri
import androidx.core.net.toUri
import androidx.media3.common.util.Log

object DeepLinkParser {
    private const val REDIRECT_URL = "redirectUrl"
    private const val EXIT_REDIRECT_URL = "exitRedirectUrl"
    private const val PRODUCT_ID = "productId"
    private const val ROUTE_HOME = "home"
    private const val ROUTE_STORIES = "stories"
    private const val ROUTE_DETAILS = "details"
    private const val ROUTE_PROFILE = "profile"
    private const val ROUTE_FAVES = "faves"
    private const val ROUTE_CATEGORY = "category"
    private const val ROUTE_CHALLENGES = "challenges"
    private const val INTERNAL_SCHEME = "parandeh"
    private const val KIDZY_HOST = "kidzy.land"
    private const val KIDZY_DEEP_LINK_PATH = "/deeplink"

    private const val TAG = "DeepLinkParser"

    fun parse(rawLink: String): DeepLinkDestination {
        val normalizedLink = DeepLinkNormalizer.normalize(rawLink)
        android.util.Log.d(TAG, "Raw deep link: $rawLink")
        android.util.Log.d(TAG, "Normalized deep link: $normalizedLink")
        val dataUri = normalizedLink.toUri()
        android.util.Log.d(TAG, "Final parsing Uri: $dataUri")

        val isKidzyDeepLink = dataUri.isKidzyDeepLink()
        val isParandehDeepLink = dataUri.scheme.equals(INTERNAL_SCHEME, ignoreCase = true)
        if (dataUri.isWebLink() && !isKidzyDeepLink) {
            android.util.Log.d(TAG, "Web link is not a Kidzy deep link; opening browser")
            return DeepLinkDestination.OpenBrowser(normalizedLink)
        }

        val redirectUrl = dataUri.getQueryParameter(REDIRECT_URL)?.takeIf { it.isNotBlank() }
        android.util.Log.d(TAG, "redirectUrl raw value: ${dataUri.getQueryParameter(REDIRECT_URL)}")
        android.util.Log.d(TAG, "redirectUrl resolved value: $redirectUrl")

        if (!isKidzyDeepLink && !dataUri.isInternalLink()) {
            android.util.Log.d(TAG, "Deep link is not internal; opening original link in browser")
            return DeepLinkDestination.OpenBrowser(normalizedLink)
        }

        val routeUri = redirectUrl?.toUri() ?: dataUri
        val unsupportedDestination =
            if (isKidzyDeepLink || isParandehDeepLink) DeepLinkDestination.NoOp
            else DeepLinkDestination.OpenBrowser(normalizedLink)

        android.util.Log.d(TAG, "routeUri: $routeUri")
        android.util.Log.d(TAG, "routeUri query: ${routeUri.query}")
        android.util.Log.d(TAG, "routeUri query parameters: ${routeUri.queryParameterNames}")

        val topLevelExitRedirectUrl =
            dataUri.getQueryParameter(EXIT_REDIRECT_URL)
                ?.takeIf { it.isNotBlank() }

        val nestedExitRedirectUrl =
            routeUri.getQueryParameter(EXIT_REDIRECT_URL)
                ?.takeIf { it.isNotBlank() }

        android.util.Log.d(
            TAG,
            "exitRedirectUrl lookup: " +
                    "topLevel=$topLevelExitRedirectUrl, " +
                    "nested=$nestedExitRedirectUrl",
        )

        val exitRedirectUrl = topLevelExitRedirectUrl ?: nestedExitRedirectUrl

        if (exitRedirectUrl == null) {
            Log.w(
                TAG,
                "exitRedirectUrl is null. " +
                        "dataUri parameters=${dataUri.queryParameterNames}, " +
                        "routeUri parameters=${routeUri.queryParameterNames}",
            )
        } else {
            android.util.Log.d(TAG, "Resolved exitRedirectUrl: $exitRedirectUrl")
        }

        val routeToken =
            routeUri.pathSegments.firstOrNull()
                ?: dataUri.toString().routeTokenFromHost()
                ?: run {
                    Log.w(TAG, "Could not resolve route token from routeUri=$routeUri")
                    return unsupportedDestination
                }

        Log.d(TAG, "Resolved routeToken: $routeToken")

        return when (routeToken.lowercase()) {
            ROUTE_HOME -> DeepLinkDestination.OpenHome
            ROUTE_STORIES -> {
                Log.d(
                    TAG,
                    "Opening story route with exitRedirectUrl=$exitRedirectUrl",
                )
                parseStory(normalizedLink, routeUri, exitRedirectUrl)
            }

            ROUTE_DETAILS -> parseStoryDetails(normalizedLink, routeUri)
            ROUTE_PROFILE -> DeepLinkDestination.EditProfile
            ROUTE_FAVES -> DeepLinkDestination.Favourites
            ROUTE_CATEGORY -> parseCategory(normalizedLink, routeUri)
            ROUTE_CHALLENGES -> DeepLinkDestination.Challenges

            else -> {
                Log.w(TAG, "Unsupported routeToken=$routeToken; destination=$unsupportedDestination")
                unsupportedDestination
            }
        }
    }

    private fun parseStory(
        link: String,
        routeUri: Uri,
        exitRedirectUrl: String?,
    ): DeepLinkDestination =
        routeUri.getQueryParameter(PRODUCT_ID)?.toLongOrNull()?.let {
            DeepLinkDestination.PlayStory(it, exitRedirectUrl)
        } ?: DeepLinkDestination.MalformedInternalLink(link)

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
                ROUTE_HOME,
                ROUTE_STORIES,
                ROUTE_DETAILS,
                ROUTE_PROFILE,
                ROUTE_FAVES,
                ROUTE_CATEGORY,
                ROUTE_CHALLENGES,
            )
            .firstOrNull { contains(it, ignoreCase = true) }

    private fun Uri.isKidzyDeepLink(): Boolean =
        scheme.equals("https", ignoreCase = true) &&
            host.equals(KIDZY_HOST, ignoreCase = true) &&
            path == KIDZY_DEEP_LINK_PATH

    private fun Uri.isWebLink(): Boolean =
        scheme.equals("http", ignoreCase = true) || scheme.equals("https", ignoreCase = true)

    private fun Uri.isInternalLink(): Boolean =
        scheme.equals(INTERNAL_SCHEME, ignoreCase = true) || scheme.isNullOrBlank()

    private fun Uri.orderedQueryValues(): List<String> =
        encodedQuery
            ?.split("&")
            ?.mapNotNull { queryPart ->
                Uri.decode(queryPart.substringAfter("=", missingDelimiterValue = ""))
            }
            .orEmpty()
}
