package ir.vidzy.data.api.middleware

import ir.vidzy.data.preferences.VidzyPreferences
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation
import java.util.UUID

/** for detecting apis that need authorization in header */
annotation class NeedAuthentication

/** Add only the standardized first-party headers, preserving existing request behavior. */
annotation class ApiHeadersOnly

/** Add user token in the request's header if needed */
class HeaderInterceptor(
    private val vidzyPreferences: VidzyPreferences,
    private val apiBaseUrlProvider: () -> String,
    private val appVersion: String,
    private val deviceName: String,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val apiBaseUrl = apiBaseUrlProvider().toHttpUrl()
        if (
            original.url.scheme != apiBaseUrl.scheme ||
                original.url.host != apiBaseUrl.host ||
                original.url.port != apiBaseUrl.port
        ) {
            return chain.proceed(original)
        }

        val requestBuilder =
            original
                .newBuilder()
                .header("Correlation-Id", UUID.randomUUID().toString())
                .header("App-Name", "VidzyTv")
                .header("App-Version", appVersion)
                .header("Platform", "android")
                .header("Device-Name", deviceName)

        val invokedMethod = original.tag(Invocation::class.java)?.method()
        if (invokedMethod?.getAnnotation(ApiHeadersOnly::class.java) != null) {
            return chain.proceed(requestBuilder.build())
        }

        requestBuilder
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept-Language", "fa")

        if (invokedMethod?.getAnnotation(NeedAuthentication::class.java) != null) {
            vidzyPreferences.userToken?.let { requestBuilder.addHeader("accessToken", it) }
        }

        vidzyPreferences.userSsoId?.let { requestBuilder.addHeader("ssoId", it.toString()) }

        return chain.proceed(requestBuilder.build())
    }
}
