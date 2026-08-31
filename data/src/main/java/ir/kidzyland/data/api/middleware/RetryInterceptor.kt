package ir.kidzyland.data.api.middleware

import okhttp3.*

class RetryInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request: Request = chain.request()
        // try the request
        var response = chain.proceed(request)

        var tryCount = 0
        while (!response.isSuccessful && tryCount < 2) {
            tryCount++
            // retry the request
            response = chain.proceed(request)
        }
        return response
    }
}
