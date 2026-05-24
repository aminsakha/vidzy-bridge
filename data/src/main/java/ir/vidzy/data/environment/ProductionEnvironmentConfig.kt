package ir.vidzy.data.environment

import ir.vidzy.domain.model.environment.EnvironmentConfig

object ProductionEnvironmentConfig : EnvironmentConfig {
    override val name: String = "Production"
    override val isProduction: Boolean = true
    override val apiBaseUrl: String = "https://api.kidzyvidzy.ir/vidzy/"
    override val imageBaseUrl: String = "https://podspace.pod.ir/api/images/"
    override val videoBaseUrl: String = "https://podspace.pod.ir/api/files/"
}
