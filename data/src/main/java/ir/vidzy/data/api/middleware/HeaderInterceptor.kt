package ir.vidzy.data.api.middleware

import android.os.Build
import android.util.Log
import ir.vidzy.data.BuildConfig
import ir.vidzy.data.preferences.VidzyPreferences
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation
import java.util.logging.Logger

/**
 * for detecting apis that need authorization in header
 */
annotation class NeedAuthentication

/**
 * some api need authentication but we want to use them in guest mode
 */
annotation class UseGuestToken


/**
 * Add user token in the request's header if needed
 */
class HeaderInterceptor constructor(private val vidzyPreferences: VidzyPreferences) : Interceptor {


    override fun intercept(chain: Interceptor.Chain): Response {

        val original = chain.request()
        val originalHttpUrl = original.url
        val requestBuilder = original.newBuilder()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept-Language", "fa")
            .url(originalHttpUrl)

        // check need authentication or not
        val needAuthAnnotation = original.tag(Invocation::class.java)?.method()
            ?.getAnnotation(NeedAuthentication::class.java)
        val useGuestTokenAnnotation = original.tag(Invocation::class.java)?.method()
            ?.getAnnotation(UseGuestToken::class.java)

        when {
            useGuestTokenAnnotation != null -> {
                vidzyPreferences.guestToken?.let {
                    requestBuilder.addHeader(
                        "accessToken",
                        vidzyPreferences.userToken ?: kotlin.run { it })
                }
            }
            needAuthAnnotation != null -> vidzyPreferences.userToken?.let {
                requestBuilder.addHeader("accessToken", it)
            }
        }

        vidzyPreferences.apply {
            userSsoId?.let {
                requestBuilder.addHeader("ssoId", it.toString())
            }

            userPhoneNumber?.let {
                requestBuilder.addHeader("mobile", it)
            }

            versionName?.let {
                requestBuilder.addHeader("versionName", it)
            }

            appVersion?.let {
                requestBuilder.addHeader("appVersion", it.toString())
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}