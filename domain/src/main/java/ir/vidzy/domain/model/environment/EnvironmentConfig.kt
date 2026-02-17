package ir.vidzy.domain.model.environment

interface EnvironmentConfig {
    val name: String
    val isProduction: Boolean
    val apiBaseUrl: String
    val imageBaseUrl: String
    val videoBaseUrl: String
}
