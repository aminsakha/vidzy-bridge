package ir.kidzyland.data.api.middleware

import android.os.Build
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.runtime.RuntimeConfig
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation
import java.util.UUID

private val NUMERIC_VERSION_PATTERN = Regex("""\d+(?:\.\d+)+""")

/** for detecting apis that need authorization in header */
annotation class NeedAuthentication

annotation class PodSpaceNeedAuthentication

/** Add user token in the request's header if needed */
class HeaderInterceptor(private val storyPreferences: StoryPreferences) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        val original = chain.request()
        val originalHttpUrl = original.url
        val apiBaseUrl = RuntimeConfig.env.apiBaseUrl.toHttpUrl()
        val requestBuilder =
            original
                .newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept-Language", "fa")
                .addHeader("Origin", "Android App")
                .url(originalHttpUrl)

        if (
            originalHttpUrl.scheme == apiBaseUrl.scheme &&
                originalHttpUrl.host == apiBaseUrl.host &&
                originalHttpUrl.port == apiBaseUrl.port
        ) {
            val appVersion =
                NUMERIC_VERSION_PATTERN.find(BuildConfig.VERSION_NAME)?.value
                    ?: BuildConfig.VERSION_NAME
            val deviceManufacturer = Build.MANUFACTURER.orEmpty().trim()
            val deviceModel = Build.MODEL.orEmpty().trim()
            val deviceName =
                when {
                    deviceManufacturer.isBlank() || deviceModel.isBlank() -> Build.MODEL
                    deviceModel.startsWith(deviceManufacturer, ignoreCase = true) -> deviceModel
                    else -> "$deviceManufacturer $deviceModel"
                }

            requestBuilder
                .header("Correlation-Id", UUID.randomUUID().toString())
                .header("App-Name", "Parande")
                .header("App-Version", appVersion)
                .header("Platform", "android")
                .header("Device-Name", deviceName)
        }

        // check need authentication or not
        val needAuthAnnotation =
            original
                .tag(Invocation::class.java)
                ?.method()
                ?.getAnnotation(NeedAuthentication::class.java)

        val podSpaceNeedAuthAnnotation =
            original
                .tag(Invocation::class.java)
                ?.method()
                ?.getAnnotation(PodSpaceNeedAuthentication::class.java)

        val userToken = storyPreferences.userToken
        if (needAuthAnnotation != null) userToken?.let { requestBuilder.header("accessToken", it) }

        if (podSpaceNeedAuthAnnotation != null)
            userToken?.let {
                requestBuilder.addHeader(BuildConfig.AUTH_KEY, "${BuildConfig.AUTH_VALUE} $it")
            }

        return chain.proceed(requestBuilder.build())
    }
}
