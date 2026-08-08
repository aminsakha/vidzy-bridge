package ir.vidzy.app.util.deeplink

object DeepLinkNormalizer {
    fun normalize(link: String): String = link.replace("&amp;", "&")
}
