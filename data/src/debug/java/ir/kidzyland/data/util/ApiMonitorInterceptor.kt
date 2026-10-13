package ir.kidzyland.data.util

import ir.kidzyland.domain.models.ApiRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.Interceptor
import okhttp3.Response
import okio.Buffer
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiMonitorInterceptor @Inject constructor() : Interceptor {

    private val _requests = mutableListOf<ApiRequest>()
    val requests: List<ApiRequest>
        get() = synchronized(_requests) { _requests.map { it.copy() } }

    private val _requestsFlow = MutableSharedFlow<List<ApiRequest>>(replay = 1)
    val requestsFlow = _requestsFlow.asSharedFlow()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val id = UUID.randomUUID().toString()
        val requestBody =
            request.body?.takeUnless { it.isOneShot() || it.isDuplex() }?.let {
                val buffer = Buffer()
                it.writeTo(buffer)
                buffer.readUtf8()
            }

        val apiRequest =
            ApiRequest(
                id = id,
                url = request.url.toString(),
                method = request.method,
                requestHeaders = request.headers.toMap(),
                requestBody = requestBody,
            )

        synchronized(_requests) {
            _requests.add(0, apiRequest)
            if (_requests.size > 100) {
                _requests.removeAt(_requests.size - 1)
            }
            _requestsFlow.tryEmit(_requests.toList())
        }

        val startNs = System.nanoTime()
        val response: Response
        try {
            response = chain.proceed(request)
        } catch (e: Exception) {
            synchronized(_requests) {
                val index = _requests.indexOfFirst { it.id == id }
                if (index != -1) {
                    _requests[index].responseBody = e.message
                    _requestsFlow.tryEmit(_requests.toList())
                }
            }
            throw e
        }

        val tookMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs)

        val responseBody =
            response.body?.let {
                val source = it.source()
                source.request(Long.MAX_VALUE)
                source.buffer.clone().readUtf8()
            }

        synchronized(_requests) {
            val index = _requests.indexOfFirst { it.id == id }
            if (index != -1) {
                _requests[index].apply {
                    this.responseCode = response.code
                    this.responseHeaders = response.headers.toMap()
                    this.responseBody = responseBody
                    this.duration = tookMs
                }
                _requestsFlow.tryEmit(_requests.toList())
            }
        }

        return response
    }

    fun clear() {
        synchronized(_requests) {
            _requests.clear()
            _requestsFlow.tryEmit(emptyList())
        }
    }
}
