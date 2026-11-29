package ir.kidzyland.story.navigation

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import kotlinx.serialization.serializer
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

internal object ParandeLinkRouter {
    private const val APP_SCHEME = "parandeh"
    private const val APP_HOST = "web.parandehapp.ir"
    private const val APP_BASE = "$APP_SCHEME://$APP_HOST"
    private val escapedAmpersand = Regex("&(?:amp;)+")

    private val matchers = listOf(
        matcher<HomeRoute>("/home"),
        matcher<PlayerRoute>("/stories?productId={storyId}"),
        matcher<AllCategoriesRoute>("/categories"),
        matcher<CategoryStoriesRoute>("/category/{parentCategoryId}"),
        matcher<CharacterStoriesRoute>("/characters/{characterId}"),
        matcher<ProfileRoute>("/profile"),
        matcher<FavoritesRoute>("/faves"),
        matcher<DownloadsRoute>("/downloads"),
        matcher<SearchRoute>("/search"),
        matcher<ChallengeListRoute>("/challenges"),
        matcher<ChallengeDetailRoute>("/challenges/{challengeId}"),
        matcher<InteractiveStoriesRoute>("/interactive-stories"),
    )

    fun resolve(url: String): Target? {
        val uri = parseUri(url.trim().replace(escapedAmpersand, "&")) ?: return null
        if (uri.host == null || uri.rawUserInfo != null || uri.port !in -1..65535 || uri.port == 0) {
            return null
        }
        val scheme = uri.scheme?.lowercase()
        return when {
            scheme == APP_SCHEME -> {
                if (!uri.host.equals(APP_HOST, ignoreCase = true) || uri.port != -1) return null
                match(uri)
            }
            scheme == "https" && uri.host.equals("kidzy.land", ignoreCase = true) &&
                uri.rawPath == "/deeplink" && (uri.port == -1 || uri.port == 443) -> {
                if (uri.queryValue("schema") != APP_SCHEME) return null
                unwrapCampaign(uri)?.let(::match)
            }
            scheme == "http" || scheme == "https" -> Target.Browser(uri.toASCIIString())
            else -> null
        }
    }

    private fun unwrapCampaign(uri: URI): URI? {
        val redirect = uri.queryValue("redirectUrl") ?: return null
        val route = parseUri(redirect.replace(" ", "%20")) ?: return null
        if (route.scheme != null || route.rawAuthority != null || !redirect.startsWith('/') ||
            redirect.startsWith("//")
        ) return null

        val path = route.rawPath
        if (path != "/stories") return parseUri(APP_BASE + path)
        val productId = route.queryValue("productId") ?: uri.queryValue("productId") ?: return null
        return parseUri("$APP_BASE$path?productId=${URLEncoder.encode(productId, "UTF-8")}")
    }

    private fun match(uri: URI): Target.Destination? {
        val query = if (uri.rawPath == "/stories") {
            val productId = uri.queryValue("productId") ?: return null
            "?productId=${URLEncoder.encode(productId, "UTF-8")}"
        } else {
            ""
        }
        val request = DeepLinkRequest(uri = "$APP_BASE${uri.rawPath}$query")
        val route = matchers.firstNotNullOfOrNull { it.match(request)?.key } ?: return null
        val hasValidId = when (route) {
            is PlayerRoute -> route.storyId > 0
            is CategoryStoriesRoute -> route.parentCategoryId > 0
            is CharacterStoriesRoute -> route.characterId > 0
            is ChallengeDetailRoute -> route.challengeId > 0
            else -> true
        }
        return if (hasValidId) Target.Destination(route) else null
    }

    private fun URI.queryValue(name: String): String? = rawQuery
        ?.split('&')?.singleOrNull { it.substringBefore('=') == name }
        ?.substringAfter('=', missingDelimiterValue = "")
        ?.let { URLDecoder.decode(it, "UTF-8") }
        ?.takeIf { it.isNotBlank() && '\uFFFD' !in it }

    private fun parseUri(value: String): URI? = runCatching { URI(value) }.getOrNull()

    private inline fun <reified T : NavKey> matcher(path: String) =
        UriDeepLinkMatcher(DeepLinkUri(APP_BASE + path), serializer<T>())

    sealed interface Target {
        data class Destination(val route: NavKey) : Target
        data class Browser(val url: String) : Target
    }
}
