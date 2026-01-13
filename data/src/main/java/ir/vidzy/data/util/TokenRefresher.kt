package ir.vidzy.data.util

import ir.vidzy.data.api.RefreshTokenApiService
import ir.vidzy.data.preferences.VidzyPreferences
import javax.inject.Inject

class TokenRefresher @Inject constructor(
    private val refreshTokenApiService: RefreshTokenApiService,
    private val vidzyPreferences: VidzyPreferences
) {

    private val RETRY_LIMIT = 2
    private var retryCounter = 0

    /**
     * Refresh token and save it in preferences then return new token, return null if can't refresh token
     */
    @Synchronized
    fun refreshToken(): String? {
        // token refreshed in another thread
        if (!vidzyPreferences.isTokenExpired() && vidzyPreferences.userToken.isNullOrEmpty()
                .not()
        ) {
            return vidzyPreferences.userToken
        }

        retryCounter += 1
        val refreshToken = vidzyPreferences.refreshToken
        val ssoId = vidzyPreferences.userSsoId?.let {
            it
        } ?: kotlin.run {
            -1
        }
        val mobile = vidzyPreferences.userPhoneNumber
        val versionName = vidzyPreferences.versionName
        val appVersion = vidzyPreferences.appVersion?.let {
            it
        } ?: kotlin.run {
            -1
        }

        refreshToken?.let {

            val tokenResponse = refreshTokenApiService.refreshToken(
                it,
                ssoId.toString(),
                mobile,
                versionName,
                appVersion.toString()
            ).execute()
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

        //Refresh Token fail when changing server configurations, set a counter to prevent a loop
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