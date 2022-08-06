package ir.kidzyland.data.api.middleware

import android.text.TextUtils
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.preferences.StoryPreferences
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation

/**
 * for detecting apis that need authorization in header
 */
annotation class NeedAuthentication
annotation class Version11

/**
 * some api need authentication but we want to use them in guest mode
 */
annotation class UseGuestToken


/**
 * Add user token in the request's header if needed
 */
class HeaderInterceptor constructor(private val storyPreferences: StoryPreferences) : Interceptor {

    private val expireTolerance = 60 * 1000 // 1 min


    override fun intercept(chain: Interceptor.Chain): Response {

        val original = chain.request()
        val originalHttpUrl = original.url
        val requestBuilder = original.newBuilder()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept-Language", "fa")
            .url(originalHttpUrl)


        // check version annotation
        original.tag(Invocation::class.java)?.method()
            ?.getAnnotation(Version11::class.java)?.let {
                requestBuilder.addHeader("X-Version", "1.1")
            }

        // check need authentication or not
        val needAuthAnnotation = original.tag(Invocation::class.java)?.method()
            ?.getAnnotation(NeedAuthentication::class.java)


        val useGuestTokenAnnotation = if (BuildConfig.FLAVOR == "bazaar") {
            original.tag(Invocation::class.java)?.method()
                ?.getAnnotation(UseGuestToken::class.java)
        } else null


        // check expire time & refresh token if needed refresh it
        if (needAuthAnnotation != null) {
            if (storyPreferences.tokenExpireTimeStamp - expireTolerance < System.currentTimeMillis()) {
                return chain.proceed(requestBuilder.build())
            }
        }

        when {
            useGuestTokenAnnotation != null -> {
                requestBuilder.addHeader(
                    "Authorization",
                    storyPreferences.userToken
                        ?: kotlin.run { "Bearer ${BuildConfig.GUEST_TOKEN}" })
            }
            needAuthAnnotation != null -> storyPreferences.userToken?.let {
                requestBuilder.addHeader("Authorization", "Bearer $it")
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}