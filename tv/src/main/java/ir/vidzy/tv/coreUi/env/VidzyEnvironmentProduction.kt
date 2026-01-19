package ir.vidzy.tv.coreUi.env

import ir.vidzy.data.runtime.VidzyEnvironment

class VidzyEnvironmentProduction(
    override val marketPage: String
) : VidzyEnvironment {
    override val name: String = "Production"
    override val isProduction: Boolean = true
    override val apiBaseUrl: String = "https://api.kidzyvidzy.ir/vidzy/"
    override val imageBaseUrl: String = "https://podspace.pod.ir/api/images/"
    override val videoBaseUrl: String = "https://podspace.pod.ir/api/files/"
    override val deepLinkBaseUrl: String =
        "https://kidzy.land/deeplink?schema=vidzy&forceOpenApp=true&market=https://kidzy.land/vidzy"
}
