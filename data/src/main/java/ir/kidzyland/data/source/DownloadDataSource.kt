package ir.kidzyland.data.source

import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import java.net.HttpURLConnection
import javax.inject.Inject

class DownloadDataSource @Inject constructor(
    private val downloadApiService: DownloadApiService,
    private val storyPreferences: StoryPreferences,
    private val refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase
) {

    suspend fun downloadRequest(entityId: Long): Result<Boolean> {

        if (!storyPreferences.isUserLoggedIn()) return Result.Error(Error.NotLoggedIn)

        return when (val response =
            downloadApiService.downloadRequest(entityId)) {
            is NetworkResponse.Success -> {
                return response.body.singleResult?.let {
                    Result.Success(it)
                } ?: kotlin.run {
                    Result.Error(Error.Unknown)
                }
            }

            is NetworkResponse.ApiError -> {
                when (response.code) {
                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(Error.AccessDenied)
                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(Error.NotFound)
                    else -> Result.Error(Error.ServerError(response.body?.getErrorMessage()))
                }
            }

            is NetworkResponse.NetworkError -> Result.Error(Error.Internet)
            else -> Result.Error(Error.Unknown)
        }
    }

    fun getToken(): String? = refreshUserTokenRepositoryUseCase.getToken()


}
