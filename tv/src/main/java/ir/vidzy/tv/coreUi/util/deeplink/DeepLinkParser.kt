package ir.vidzy.tv.coreUi.util.deeplink

import android.net.Uri

private const val ACTION_OPEN_FILM = "films"
private const val ACTION_OPEN_SEASON = "episodes"
private const val ACTION_OPEN_SERIAL = "seasons"
private const val ACTION_EDIT_PROFILE = "profile"
private const val ACTION_OPEN_TAG_DATA = "tag-data"
private const val REDIRECT_URL_KEY = "redirectUrl"

fun parseDeepLinkDestination(link: String, dataUri: Uri?): DeepLinkDestination {
    fun extractRedirectOrLastPathValue(): String? {
        return dataUri?.getQueryParameter(REDIRECT_URL_KEY)?.substringAfterLast('/')
            ?: dataUri?.lastPathSegment
    }

    return when {
        link.contains(ACTION_OPEN_FILM, ignoreCase = true) -> {
            val videoIdText = extractRedirectOrLastPathValue()
            val videoId = videoIdText?.toLongOrNull()
            when {
                videoId != null -> DeepLinkDestination.OpenFilm(videoId)
                videoIdText != null -> DeepLinkDestination.FinishCurrentActivity
                else -> DeepLinkDestination.NoOp
            }
        }

        link.contains(ACTION_OPEN_SEASON, ignoreCase = true) -> {
            val seasonIdText = extractRedirectOrLastPathValue()
            val seasonId = seasonIdText?.toLongOrNull()
            when {
                seasonId != null -> DeepLinkDestination.OpenSeason(seasonId)
                seasonIdText != null -> DeepLinkDestination.FinishCurrentActivity
                else -> DeepLinkDestination.NoOp
            }
        }

        link.contains(ACTION_OPEN_SERIAL, ignoreCase = true) -> {
            val serialIdText = extractRedirectOrLastPathValue()
            val serialId = serialIdText?.toLongOrNull()
            when {
                serialId != null -> DeepLinkDestination.OpenSerial(serialId)
                serialIdText != null -> DeepLinkDestination.FinishCurrentActivity
                else -> DeepLinkDestination.NoOp
            }
        }

        link.contains(ACTION_EDIT_PROFILE, ignoreCase = true) -> {
            DeepLinkDestination.OpenProfile
        }

        link.contains(ACTION_OPEN_TAG_DATA, ignoreCase = true) -> {
            val redirectUrl = dataUri?.getQueryParameter(REDIRECT_URL_KEY) ?: dataUri?.path
            val tagId = redirectUrl?.substringAfterLast('/')?.trim()?.takeIf { it.isNotEmpty() }
            val tags = tagId?.let(::listOf) ?: emptyList()
            if (tags.isEmpty()) {
                DeepLinkDestination.FinishCurrentActivity
            } else {
                DeepLinkDestination.OpenTagData(tags)
            }
        }

        else -> {
            DeepLinkDestination.OpenBrowser(link)
        }
    }
}
