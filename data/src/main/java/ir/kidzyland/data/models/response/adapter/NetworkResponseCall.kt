package ir.kidzyland.data.models.response.adapter

import android.util.Log
import ir.kidzyland.connectivitymanager.CheckConnectivityModule
import ir.kidzyland.domain.base.Error
import okhttp3.Request
import okhttp3.ResponseBody
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Converter
import retrofit2.Response
import java.net.HttpURLConnection

internal class NetworkResponseCall<S : Any, E : Any>(
    private val delegate: Call<S>,
    private val errorConverter: Converter<ResponseBody, E>
) : Call<NetworkResponse<S, E>> {

    private final val UPGRADE_REQUIRED_CLIENT = 426

    override fun enqueue(callback: Callback<NetworkResponse<S, E>>) {
        return delegate.enqueue(object : Callback<S> {
            override fun onResponse(call: Call<S>, response: Response<S>) {
                val body = response.body()
                val code = response.code()
                val error = response.errorBody()

                Log.d("Network", "body => $body")
                Log.d("Network", "code => $code")

                if (response.isSuccessful) {
                    if (body != null) {
                        Log.d("Network", "success has body")
                        callback.onResponse(
                            this@NetworkResponseCall,
                            Response.success(NetworkResponse.Success(body))
                        )
                    } else {
                        Log.d("Network", "success without body")
                        // Response is successful but the body is null
                        callback.onResponse(
                            this@NetworkResponseCall,
                            Response.success(NetworkResponse.UnknownError(null))
                        )
                    }
                } else {
                    val errorBody = when {
                        error == null -> null
                        error.contentLength() == 0L -> null
                        else -> try {
                            errorConverter.convert(error)
                        } catch (ex: Exception) {
                            null
                        }
                    }
                    when {
                        code == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                            Log.d("Network", "401 error")
                            callback.onResponse(
                                this@NetworkResponseCall,
                                Response.success(
                                    NetworkResponse.AuthenticationError(
                                        errorBody,
                                        code
                                    )
                                )
                            )
                        }
                        code == UPGRADE_REQUIRED_CLIENT -> {
                            Log.d("Network", "426 error")
                            callback.onResponse(
                                this@NetworkResponseCall,
                                Response.success(
                                    NetworkResponse.UpgradeRequiredError(
                                        null
                                    )
                                )
                            )
                        }
                        errorBody != null -> {
                            Log.d("Network", "error has body")
                            callback.onResponse(
                                this@NetworkResponseCall,
                                Response.success(NetworkResponse.ApiError(errorBody, code))
                            )
                        }
                        else -> {
                            Log.d("Network", "error without body")
                            callback.onResponse(
                                this@NetworkResponseCall,
                                Response.success(NetworkResponse.UnknownError(null))
                            )
                        }
                    }
                }
            }

            override fun onFailure(call: Call<S>, throwable: Throwable) {
                val networkResponse =
                    if (CheckConnectivityModule.checkHasConnectionAndInternet() == CheckConnectivityModule.ConnectivityState.HASINTERNET) {
                        NetworkResponse.UnknownError(throwable)
                    } else {
                        NetworkResponse.NetworkError(throwable)
                    }
                callback.onResponse(this@NetworkResponseCall, Response.success(networkResponse))
            }
        })
    }

    override fun isExecuted() = delegate.isExecuted

    override fun clone() = NetworkResponseCall(delegate.clone(), errorConverter)

    override fun isCanceled() = delegate.isCanceled

    override fun cancel() = delegate.cancel()

    override fun execute(): Response<NetworkResponse<S, E>> {
        throw UnsupportedOperationException("NetworkResponseCall doesn't support execute")
    }

    override fun request(): Request = delegate.request()
    override fun timeout(): Timeout = delegate.timeout()


}
