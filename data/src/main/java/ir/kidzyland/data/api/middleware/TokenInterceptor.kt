package ir.kidzyland.data.api.middleware

import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.preferences.StoryPreferences
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.Invocation

/** for detecting apis that need authorization in header */
annotation class NeedAuthentication

annotation class PodSpaceNeedAuthentication

/** Add user token in the request's header if needed */
class HeaderInterceptor(private val storyPreferences: StoryPreferences) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        val original = chain.request()
        val originalHttpUrl = original.url
        val requestBuilder =
            original
                .newBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept-Language", "fa")
                .addHeader("App-Version", BuildConfig.VERSION_NAME)
                .addHeader("Origin", "Android App")
                .url(originalHttpUrl)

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
