package ir.kidzyland.data.runtime

interface ParandeEnvironment {
    val name: String
    val isProduction: Boolean
    val apiBaseUrl: String
    val imageBaseUrl: String
    val fileBaseUrl: String
    val podSpaceBaseUrl: String
    val deepLinkBaseUrl: String
    val deepLinkMarketUrl: String
    val marketPage: String
}
