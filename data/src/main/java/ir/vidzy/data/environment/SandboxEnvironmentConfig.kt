package ir.vidzy.data.environment

import ir.vidzy.domain.model.environment.EnvironmentConfig

object SandboxEnvironmentConfig : EnvironmentConfig {
    override val name: String = "Sandbox"
    override val isProduction: Boolean = false
    override val apiBaseUrl: String = "https://sandbox-api.kidzyvidzy.ir/vidzy/"
    override val imageBaseUrl: String = "https://podspace.sandpod.ir/api/images/"
    override val videoBaseUrl: String = "https://podspace.sandpod.ir/api/files/"
}
