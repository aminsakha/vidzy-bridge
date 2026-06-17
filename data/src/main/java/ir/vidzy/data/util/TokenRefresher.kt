package ir.vidzy.data.util

import ir.vidzy.data.BuildConfig
import ir.vidzy.data.api.RefreshTokenApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.util.ITokenRefresher
import javax.inject.Inject

class TokenRefresher
@Inject
constructor(
    private val refreshTokenApiService: RefreshTokenApiService,
    private val vidzyPreferences: VidzyPreferences,
) : ITokenRefresher {

    private val RETRY_LIMIT = 2
    private var retryCounter = 0

    /**
     * Refresh token and save it in preferences then return new token, return null if can't refresh
     * token
     */
    @Synchronized
    override fun refreshToken(): String? {
        // token refreshed in another thread
        if (
            !vidzyPreferences.isTokenExpired() && vidzyPreferences.userToken.isNullOrEmpty().not()
        ) {
            return vidzyPreferences.userToken
        }

        retryCounter += 1
        val refreshToken = vidzyPreferences.refreshToken
        refreshToken?.let {
            val appVersion = BuildConfig.VERSION_CODE ?: -1
            val tokenResponse =
                refreshTokenApiService
                    .refreshToken(refreshToken = it, appVersion = appVersion.toString())
                    .execute()
            if (tokenResponse.isSuccessful) {
                resetCounter()
                // save new token
                tokenResponse.body()?.singleResult?.let { result ->
                    vidzyPreferences.userToken = result.accessToken
                    vidzyPreferences.refreshToken = result.refreshToken
                    vidzyPreferences.updateTokenTime()
                    return result.accessToken
                }
            }
        }

        // Refresh Token fail when changing server configurations, set a counter to prevent a loop
        if (counterHitLimit()) {
            resetCounter()
            vidzyPreferences.clearAll()
        }

        return null
    }

    private fun resetCounter() {
        retryCounter = 0
    }

    private fun counterHitLimit(): Boolean = retryCounter >= RETRY_LIMIT
}
