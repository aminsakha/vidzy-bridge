package ir.kidzyland.story.env

import ir.kidzyland.data.runtime.ParandeEnvironment

class ParandeEnvironmentSandbox(
    override val marketPage: String,
) : ParandeEnvironment {
    override val name: String = "Sandbox"
    override val isProduction: Boolean = false
    override val apiBaseUrl: String = "https://story.sandpod.ir/story/"
    override val imageBaseUrl: String = "https://podspace.sandpod.ir/api/images/"
    override val fileBaseUrl: String = "https://podspace.sandpod.ir/api/files/"
    override val podSpaceBaseUrl: String = "https://podspace.sandpod.ir/"
    override val deepLinkBaseUrl: String = "https://kidzy-land.sandpod.ir/deeplink"
    override val deepLinkMarketUrl: String = "https://kidzy.land/parandeh"
}
