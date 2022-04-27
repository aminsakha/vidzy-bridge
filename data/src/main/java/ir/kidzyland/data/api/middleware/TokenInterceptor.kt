package ir.kidzyland.data.api.middleware

import android.text.TextUtils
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
        original.tag(Invocation::class.java)?.method()
            ?.getAnnotation(NeedAuthentication::class.java)
            ?: return chain.proceed(requestBuilder.build())

        // check expire time & refresh token if needed refresh it
        if (storyPreferences.tokenExpireTimeStamp - expireTolerance < System.currentTimeMillis()) {
            return chain.proceed(requestBuilder.build())
        }

        // if token is null or empty, returning
        val accessToken = storyPreferences.userToken
        val refreshToken = storyPreferences.refreshToken

        // if both access token and refresh token are empty, cant do anything
        if (TextUtils.isEmpty(accessToken) && TextUtils.isEmpty(storyPreferences.refreshToken))
            return chain.proceed(requestBuilder.build())

        requestBuilder
            .addHeader("Authorization", "Bearer $accessToken")

        return chain.proceed(requestBuilder.build())
    }
}