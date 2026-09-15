package ir.kidzyland.story.feature.login.device

interface LoginDeviceTokenProvider {
    suspend fun getToken(): String?
}
