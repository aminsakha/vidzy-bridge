package ir.kidzyland.data.environment

import ir.kidzyland.domain.models.environment.EnvironmentConfig

object SandboxEnvironmentConfig : EnvironmentConfig {
    override val name: String = "Sandbox"
    override val marketPage: String = getMarketUrl()
    override val isProduction: Boolean = false
    override val apiBaseUrl: String = "https://story.sandpod.ir/story/"
    override val imageBaseUrl: String = "https://podspace.sandpod.ir/api/images/"
    override val fileBaseUrl: String = "https://podspace.sandpod.ir/api/files/"
    override val podSpaceBaseUrl: String = "https://podspace.sandpod.ir/"
}
