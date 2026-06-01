package ir.vidzy.tv.coreUi.util.deeplink

sealed interface DeepLinkDestination {
    data class OpenFilm(val videoId: Long) : DeepLinkDestination

    data class OpenSeason(val seasonId: Long) : DeepLinkDestination

    data class OpenSerial(val serialId: Long) : DeepLinkDestination

    data object OpenProfile : DeepLinkDestination

    data class OpenTagData(val tags: List<String>) : DeepLinkDestination

    data class OpenBrowser(val url: String) : DeepLinkDestination

    data object FinishCurrentActivity : DeepLinkDestination

    data object NoOp : DeepLinkDestination
}
