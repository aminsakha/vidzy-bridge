package ir.kidzyland.data.source.remote

import ir.kidzy.logger.Logger
import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadDetailItem
import retrofit2.HttpException
import java.net.HttpURLConnection
import javax.inject.Inject

class RemoteDownloadDataSource @Inject constructor(
    private val downloadApiService: DownloadApiService,
    private val storyPreferences: StoryPreferences
) {

    suspend fun getDownloadDetail(
        entityId: Long,
    ): Result<DownloadDetailItem> {
        return when (
            val response = downloadApiService.getDownloadDetail(entityId)
        ) {
            is NetworkResponse.Success -> {

                val singleResult =
                    response.body.singleResult ?: return Result.Error(Error.EmptyResult)
                if (singleResult.progressiveLink == null) return Result.Error(Error.EmptyResult)

                return Result.Success(singleResult.toDomain())
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body.getErrorMessage()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }


    suspend fun getNewChunk(url: String, range: String): Result<ByteArray> {
        return try {
            val response =
                downloadApiService.progressive(url, range, storyPreferences.userToken)
                    .byteStream().readBytes()

            if (response.isNotEmpty()) {
                Result.Success(response)
            } else {
                Result.Error(Error.EmptyResult)
            }
        } catch (e: Exception) {
            if (e is HttpException) {
                when (e.code()) {
                    HttpURLConnection.HTTP_GONE -> Result.Error(Error.NotFound)
                    HttpURLConnection.HTTP_UNAUTHORIZED -> Result.Error(Error.TokenExpired)
                    else -> Result.Error(Error.Unknown)
                }
            }
            Logger.d("DOWNLOAD", "Exception =$e , ${e.message} = ${e.cause}")

            Result.Error(Error.Unknown)
        }
    }


}