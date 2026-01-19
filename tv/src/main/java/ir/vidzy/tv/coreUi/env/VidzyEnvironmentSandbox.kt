package ir.vidzy.tv.coreUi.env

import ir.vidzy.data.runtime.VidzyEnvironment

class VidzyEnvironmentSandbox(
    override val marketPage: String
) : VidzyEnvironment {
    override val name: String = "Sandbox"
    override val isProduction: Boolean = false
    override val apiBaseUrl: String = "https://sandbox-api.kidzyvidzy.ir/vidzy/"
    override val imageBaseUrl: String = "https://podspace.sandpod.ir/api/images/"
    override val videoBaseUrl: String = "https://podspace.sandpod.ir/api/files/"
    override val deepLinkBaseUrl: String =
        "https://sandbox.kidzy.land/deeplink?schema=vidzy&forceOpenApp=true&market=https://sandbox.kidzy.land/vidzy"
}
