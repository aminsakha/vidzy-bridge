package ir.kidzyland.story.util.deeplink

object DeepLinkNormalizer {
    fun normalize(link: String): String = link.replace("&amp;", "&")
}
