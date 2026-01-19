package ir.kidzyland.data.source

import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import javax.inject.Inject

class DownloadDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val downloadApiService: DownloadApiService,
    private val refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase
) : BaseDataSource {

    suspend fun downloadRequest(entityId: Long): Result<Boolean> {

        if (!storyPreferences.isUserLoggedIn()) return Result.Error(Error.NotLoggedIn)

        return downloadApiService.downloadRequest(entityId).mapEntityOrError(
            onSuccess = {
                it.singleResult
            },
            toDomain = {
                it
            },
        )
    }

    fun getToken(): String? = refreshUserTokenRepositoryUseCase.getToken()

}
