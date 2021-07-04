package ir.vidzy.data.api.middleware

import android.text.TextUtils
import ir.vidzy.data.preferences.VidzyPreferences
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation

/**
 * for detecting apis that need authorization in header
 */
annotation class NeedAuthentication


/**
 * Add user token in the request's header if needed
 */
class TokenInterceptor constructor(private val vidzyPreferences: VidzyPreferences) : Interceptor {


    override fun intercept(chain: Interceptor.Chain): Response {

        val original = chain.request()
        val originalHttpUrl = original.url()
        val requestBuilder = original.newBuilder()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept-Language", "fa")
            .url(originalHttpUrl)

        // check need authentication or not
        original.tag(Invocation::class.java)?.method()
            ?.getAnnotation(NeedAuthentication::class.java)
            ?: return chain.proceed(requestBuilder.build())

        // if token is null or empty, returning
        val accessToken = vidzyPreferences.userToken
        val refreshToken = vidzyPreferences.refreshToken

        // if both access token and refresh token are empty, cant do anything
        if (TextUtils.isEmpty(accessToken) && TextUtils.isEmpty(refreshToken))
            return chain.proceed(requestBuilder.build())

        requestBuilder
            .addHeader("Authorization", "Bearer $accessToken")

        return chain.proceed(requestBuilder.build())
    }
}