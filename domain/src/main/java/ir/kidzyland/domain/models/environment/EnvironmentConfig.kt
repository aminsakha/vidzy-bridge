package ir.kidzyland.domain.models.environment

interface EnvironmentConfig {
    val name: String
    val isProduction: Boolean
    val apiBaseUrl: String
    val imageBaseUrl: String
    val fileBaseUrl: String
    val podSpaceBaseUrl: String
    val marketPage: String
}
