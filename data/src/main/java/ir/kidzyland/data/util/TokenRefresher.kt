package ir.kidzyland.data.util

import ir.kidzyland.data.api.RefreshTokenApiService
import ir.kidzyland.data.preferences.StoryPreferences
import javax.inject.Inject

class TokenRefresher
@Inject
constructor(
    private val refreshTokenApiService: RefreshTokenApiService,
    private val storyPreferences: StoryPreferences,
) {

    private val RETRY_LIMIT = 2
    private var retryCounter = 0

    /**
     * Refresh token and save it in preferences then return new token, return null if can't refresh
     * token
     */
    @Synchronized
    fun refreshToken(): String? {
        if (
            !storyPreferences.isTokenExpired() && storyPreferences.userToken.isNullOrEmpty().not()
        ) {
            return storyPreferences.userToken
        }
        retryCounter += 1
        val refreshToken = storyPreferences.refreshToken
        refreshToken?.let {
            val tokenResponse = refreshTokenApiService.refreshToken(it).execute()
            if (tokenResponse.isSuccessful) {
                resetCounter()
                // save new token
                val body = tokenResponse.body()

                storyPreferences.updateToken(
                    body?.singleResult?.accessToken,
                    body?.singleResult?.refreshToken,
                )

                return body?.singleResult?.accessToken
            }
        }

        // Refresh Token fail when changing server configurations, set a counter to prevent a loop
        if (counterHitLimit()) {
            resetCounter()
            storyPreferences.clearAll()
        }

        return null
    }

    private fun resetCounter() {
        retryCounter = 0
    }

    private fun counterHitLimit(): Boolean = retryCounter >= RETRY_LIMIT
}
