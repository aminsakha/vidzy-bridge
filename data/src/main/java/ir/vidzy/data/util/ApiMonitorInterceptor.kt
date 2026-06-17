package ir.vidzy.data.util

import ir.vidzy.domain.model.ApiRequest
import ir.vidzy.domain.model.ApiResponse
import ir.vidzy.domain.util.IApiMonitor
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer

@Singleton
class ApiMonitorInterceptor @Inject constructor() : Interceptor, IApiMonitor {

    private val _requests = MutableStateFlow<List<ApiRequest>>(emptyList())
    override val requestsFlow: StateFlow<List<ApiRequest>> = _requests.asStateFlow()

    val requests: List<ApiRequest>
        get() = _requests.value

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val requestId = UUID.randomUUID().toString()

        val startTime = System.currentTimeMillis()

        return try {
            val response = chain.proceed(request)
            val duration = System.currentTimeMillis() - startTime

            val apiRequest =
                ApiRequest(
                    id = requestId,
                    url = request.url.toString(),
                    method = request.method,
                    headers = request.headers.toMap(),
                    body =
                        request.body?.let { body ->
                            val buffer = Buffer()
                            body.writeTo(buffer)
                            buffer.readUtf8()
                        },
                    response =
                        ApiResponse(
                            statusCode = response.code,
                            headers = response.headers.toMap(),
                            body = response.peekBody(1024 * 1024).string(), // 1MB limit
                            duration = duration,
                            isSuccessful = response.isSuccessful,
                        ),
                )
            _requests.update { it + apiRequest }

            response
        } catch (e: Exception) {
            val duration = System.currentTimeMillis() - startTime

            val apiRequest =
                ApiRequest(
                    id = requestId,
                    url = request.url.toString(),
                    method = request.method,
                    headers = request.headers.toMap(),
                    body =
                        request.body?.let { body ->
                            val buffer = Buffer()
                            body.writeTo(buffer)
                            buffer.readUtf8()
                        },
                    response =
                        ApiResponse(
                            statusCode = -1,
                            headers = emptyMap(),
                            body = null,
                            duration = duration,
                            isSuccessful = false,
                            error = e.message,
                        ),
                )
            _requests.update { it + apiRequest }
            throw e
        }
    }

    override fun clear() {
        _requests.value = emptyList()
    }
}
