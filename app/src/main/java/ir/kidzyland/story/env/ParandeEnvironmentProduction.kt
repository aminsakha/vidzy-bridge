package ir.kidzyland.story.env

import ir.kidzyland.data.runtime.ParandeEnvironment

class ParandeEnvironmentProduction(
    override val marketPage: String,
) : ParandeEnvironment {
    override val name: String = "Production"
    override val isProduction: Boolean = true
    override val apiBaseUrl: String = "https://kidzystory.podland.ir/story/"
    override val imageBaseUrl: String = "https://podspace.pod.ir/api/images/"
    override val fileBaseUrl: String = "https://podspace.pod.ir/api/files/"
    override val podSpaceBaseUrl: String = "https://podspace.pod.ir/"
    override val deepLinkBaseUrl: String = "https://kidzy.land/deeplink"
    override val deepLinkMarketUrl: String = "https://kidzy.land/parandeh"
}
