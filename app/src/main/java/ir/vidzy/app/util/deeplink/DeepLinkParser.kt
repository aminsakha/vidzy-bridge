package ir.vidzy.app.util.deeplink

import androidx.core.net.toUri
import ir.vidzy.app.view.activity.MainActivity

private const val ACTION_OPEN_FILM = "films"
private const val ACTION_OPEN_HOME = "home"
private const val ACTION_OPEN_SERIAL_LIST = "serials"
private const val ACTION_OPEN_SEASON = "episodes"
private const val ACTION_OPEN_SERIAL = "seasons"
private const val ACTION_EDIT_PROFILE = "profile"
private const val ACTION_OPEN_SUBSCRIPTION = "users/subscription"
private const val ACTION_OPEN_TAG_DATA = "tag-data"
private const val ACTION_OPEN_CHALLENGE = "challenges"

private const val REDIRECT_URL_KEY = "redirectUrl"

fun parseDeepLinkDestination(link: String): DeepLinkDestination {
    val normalizedLink = DeepLinkNormalizer.normalize(link)
    val dataUri = normalizedLink.toUri()
    val isKidzyHost = dataUri.host.equals("kidzy.land", ignoreCase = true)
    val isKidzyDeepLink =
        isKidzyHost &&
            dataUri.scheme.equals("https", ignoreCase = true) &&
            dataUri.path == "/deeplink"
    val isVidzyAppLink =
        (
            dataUri.scheme.equals("https", ignoreCase = true) ||
                dataUri.scheme.equals("vdz", ignoreCase = true) ||
                dataUri.scheme.equals("vidzy", ignoreCase = true)
        ) &&
            (
                dataUri.host.equals("vdz.vidzy.com", ignoreCase = true) ||
                    dataUri.host.equals("web.vidzy.ir", ignoreCase = true)
            )

    if (isKidzyHost && !isKidzyDeepLink) {
        return DeepLinkDestination.OpenBrowser(normalizedLink)
    }

    fun extractRedirectOrLastPathValue(): String? {
        return dataUri.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')
            ?: dataUri.lastPathSegment
    }

    fun extractRedirectOrLastPathLong(): Long? {
        return extractRedirectOrLastPathValue()?.toLongOrNull()
    }

    return when {
        extractRedirectOrLastPathValue().equals(ACTION_OPEN_FILM, ignoreCase = true) -> {
            DeepLinkDestination.OpenFilmList
        }

        extractRedirectOrLastPathValue().equals(ACTION_OPEN_SERIAL_LIST, ignoreCase = true) -> {
            DeepLinkDestination.OpenSerialList
        }

        normalizedLink.contains(ACTION_OPEN_HOME, ignoreCase = true) -> {
            DeepLinkDestination.OpenHome
        }

        normalizedLink.contains(ACTION_OPEN_SUBSCRIPTION, ignoreCase = true) -> {
            DeepLinkDestination.OpenSubscription(subscriptionId = extractRedirectOrLastPathLong())
        }

        normalizedLink.contains(MainActivity.ACTION_BUY_SUBSCRIPTION, ignoreCase = true) -> {
            DeepLinkDestination.BuySubscription(dataUri)
        }

        normalizedLink.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
            val videoIdText = extractRedirectOrLastPathValue()
            val videoId = videoIdText?.toLongOrNull()
            when {
                videoId != null -> DeepLinkDestination.OpenFilm(videoId)
                videoIdText != null -> DeepLinkDestination.FinishCurrentActivity
                else -> DeepLinkDestination.NoOp
            }
        }

        normalizedLink.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
            val seasonIdText = extractRedirectOrLastPathValue()
            val seasonId = seasonIdText?.toLongOrNull()
            when {
                seasonId != null -> DeepLinkDestination.OpenSeason(seasonId)
                seasonIdText != null -> DeepLinkDestination.FinishCurrentActivity
                else -> DeepLinkDestination.NoOp
            }
        }

        normalizedLink.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
            val serialIdText = extractRedirectOrLastPathValue()
            val serialId = serialIdText?.toLongOrNull()
            when {
                serialId != null -> DeepLinkDestination.OpenSerial(serialId)
                serialIdText != null -> DeepLinkDestination.FinishCurrentActivity
                else -> DeepLinkDestination.NoOp
            }
        }

        normalizedLink.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
            DeepLinkDestination.OpenProfile
        }

        normalizedLink.contains(ACTION_OPEN_TAG_DATA, ignoreCase = true) -> {
            val redirectUrl = dataUri.getQueryParameter(REDIRECT_URL_KEY) ?: dataUri.path
            val tagId = redirectUrl?.substringAfterLast('/')?.trim()?.takeIf { it.isNotEmpty() }
            val tags = tagId?.let(::listOf) ?: emptyList()
            if (tags.isEmpty()) {
                DeepLinkDestination.FinishCurrentActivity
            } else {
                DeepLinkDestination.OpenTagData(tags)
            }
        }

        normalizedLink.contains(ACTION_OPEN_CHALLENGE, ignoreCase = true) -> {
            val entityId = extractRedirectOrLastPathLong()
            if (entityId != null) {
                DeepLinkDestination.OpenChallenge(entityId)
            } else {
                DeepLinkDestination.OpenChallengeList
            }
        }

        else -> {
            if (isKidzyDeepLink || isVidzyAppLink) {
                DeepLinkDestination.NoOp
            } else {
                DeepLinkDestination.OpenBrowser(normalizedLink)
            }
        }
    }
}
