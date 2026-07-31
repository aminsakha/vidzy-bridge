package ir.vidzy.app.util.deeplink

import android.net.Uri

sealed interface DeepLinkDestination {
    data object OpenHome : DeepLinkDestination

    data class OpenSubscription(val subscriptionId: Long?) : DeepLinkDestination

    data class BuySubscription(val uri: Uri) : DeepLinkDestination

    data object OpenFilmList : DeepLinkDestination

    data object OpenSerialList : DeepLinkDestination

    data class OpenFilm(val videoId: Long) : DeepLinkDestination

    data class OpenSeason(val seasonId: Long) : DeepLinkDestination

    data class OpenSerial(val serialId: Long) : DeepLinkDestination

    data object OpenProfile : DeepLinkDestination

    data class OpenTagData(val tags: List<String>) : DeepLinkDestination

    data class OpenChallenge(val entityId: Long) : DeepLinkDestination

    data object OpenChallengeList : DeepLinkDestination

    data class OpenBrowser(val url: String) : DeepLinkDestination

    data object FinishCurrentActivity : DeepLinkDestination

    data object NoOp : DeepLinkDestination
}
