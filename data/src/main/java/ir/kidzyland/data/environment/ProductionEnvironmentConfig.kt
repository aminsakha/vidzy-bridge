package ir.kidzyland.data.environment

import ir.kidzyland.domain.models.environment.EnvironmentConfig

object ProductionEnvironmentConfig : EnvironmentConfig {
    override val name: String = "Production"
    override val marketPage: String = getMarketUrl()
    override val isProduction: Boolean = true
    override val apiBaseUrl: String = "https://kidzystory.podland.ir/story/"
    override val imageBaseUrl: String = "https://podspace.pod.ir/api/images/"
    override val fileBaseUrl: String = "https://podspace.pod.ir/api/files/"
    override val podSpaceBaseUrl: String = "https://podspace.pod.ir/"
}
