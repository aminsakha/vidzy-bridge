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

        vidzyPreferences.userToken?.let {
            requestBuilder.addHeader("accessToken", it)
        } ?: kotlin.run {
            return chain.proceed(requestBuilder.build())
        }

        return chain.proceed(requestBuilder.build())
    }
}