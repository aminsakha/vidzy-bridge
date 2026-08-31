package ir.kidzyland.story.util.deeplink

sealed interface DeepLinkDestination {
    data object OpenHome : DeepLinkDestination

    data class PlayStory(val productId: Long, val exitRedirectUrl: String? = null) :
        DeepLinkDestination

    data class StoryDetails(val productId: Long) : DeepLinkDestination

    data class OpenCategory(val categoryId: Long, val title: String?, val imageHash: String?) :
        DeepLinkDestination

    data object EditProfile : DeepLinkDestination

    data object Favourites : DeepLinkDestination

    data object Challenges : DeepLinkDestination

    data object NoOp : DeepLinkDestination

    data class OpenBrowser(val link: String) : DeepLinkDestination

    data class MalformedInternalLink(val link: String) : DeepLinkDestination
}
