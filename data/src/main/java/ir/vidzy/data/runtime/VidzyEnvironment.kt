package ir.vidzy.data.runtime

interface VidzyEnvironment {
    val name: String
    val isProduction: Boolean
    val apiBaseUrl: String
    val imageBaseUrl: String
    val videoBaseUrl: String
    val deepLinkBaseUrl: String
    val marketPage: String
}
