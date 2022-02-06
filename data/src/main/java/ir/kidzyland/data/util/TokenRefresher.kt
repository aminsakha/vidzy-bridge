package ir.kidzyland.data.util

import ir.kidzyland.data.api.RefreshTokenApiService
import ir.kidzyland.data.models.body.RefreshTokenBody
import ir.kidzyland.data.models.event.ForceLogoutEvent
import ir.kidzyland.data.preferences.StoryPreferences
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class TokenRefresher @Inject constructor(
    private val refreshTokenApiService: RefreshTokenApiService,
    private val storyPreferences: StoryPreferences
) {

    private val RETRY_LIMIT = 3
    private var retryCounter = 0

    /**
     * Refresh token and save it in preferences then return new token, return null if can't refresh token
     */
    fun refreshToken(): String? {
        retryCounter += 1
        val refreshToken = storyPreferences.refreshToken
        refreshToken?.let {
            val tokenResponse = refreshTokenApiService.refreshToken(RefreshTokenBody(it)).execute()
            if (tokenResponse.isSuccessful) {
                resetCounter()
                // save new token
                val body = tokenResponse.body()!!
                storyPreferences.userToken = body.accessToken
                storyPreferences.refreshToken = body.refreshToken
                storyPreferences.tokenExpireTime = body.expiresIn.toLong()

                return body.accessToken
            }
        }

        //Refresh Token fail when changing server configurations, set a counter to prevent a loop
        if (counterHitLimit()) {
            resetCounter()
            storyPreferences.clearAll()

            EventBus.getDefault().post(ForceLogoutEvent())
        }


        return null
    }

    private fun resetCounter() {
        retryCounter = 0
    }

    private fun counterHitLimit(): Boolean = retryCounter >= RETRY_LIMIT

}