package ir.vidzy.core.data

import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import ir.vidzy.core.domain.DataError
import ir.vidzy.core.domain.Result
import java.io.EOFException
import java.io.InterruptedIOException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.HttpException
import retrofit2.Response

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<ApiEnvelope<T>>,
): Result<T?, DataError.Network> =
    try {
        val response = apiCall()

        when {
            !response.isSuccessful -> Result.Failure(HttpErrorMapper.map(response.code()))
            response.body() == null -> Result.Failure(DataError.Network.SERIALIZATION)
            response.body()!!.hasError -> Result.Failure(DataError.Network.SERVER_ERROR)
            else -> Result.Success(response.body()!!.result)
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: SocketTimeoutException) {
        Result.Failure(DataError.Network.REQUEST_TIMEOUT)
    } catch (exception: TimeoutException) {
        Result.Failure(DataError.Network.REQUEST_TIMEOUT)
    } catch (exception: EOFException) {
        Result.Failure(DataError.Network.SERIALIZATION)
    } catch (exception: MalformedJsonException) {
        Result.Failure(DataError.Network.SERIALIZATION)
    } catch (exception: JsonParseException) {
        Result.Failure(DataError.Network.SERIALIZATION)
    } catch (exception: UnknownHostException) {
        Result.Failure(DataError.Network.NO_INTERNET)
    } catch (exception: ConnectException) {
        Result.Failure(DataError.Network.NO_INTERNET)
    } catch (exception: NoRouteToHostException) {
        Result.Failure(DataError.Network.NO_INTERNET)
    } catch (exception: InterruptedIOException) {
        Result.Failure(DataError.Network.REQUEST_TIMEOUT)
    } catch (exception: HttpException) {
        Result.Failure(HttpErrorMapper.map(exception.code()))
    } catch (exception: IOException) {
        Result.Failure(DataError.Network.NO_INTERNET)
    } catch (exception: Exception) {
        Result.Failure(DataError.Network.UNKNOWN)
    }
