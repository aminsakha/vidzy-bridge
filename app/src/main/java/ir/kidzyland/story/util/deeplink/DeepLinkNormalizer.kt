package ir.kidzyland.story.util.deeplink

object DeepLinkNormalizer {
    private val escapedAmpersand = Regex("&(?:amp;)+")

    fun normalize(link: String): String = link.replace(escapedAmpersand, "&")
}
