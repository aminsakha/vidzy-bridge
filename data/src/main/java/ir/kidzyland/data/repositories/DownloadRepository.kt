package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.remote.DownloadRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IAuthRepository
import ir.kidzyland.domain.repositories.IDownloadRepository
import javax.inject.Inject

class DownloadRepository @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val downloadRemoteDataSource: DownloadRemoteDataSource,
    private val authRepository: IAuthRepository
) : BaseRepository, IDownloadRepository {

    override suspend fun downloadRequest(
        entityId: Long
    ): Result<Boolean> {
        return requireLogin {
            downloadRemoteDataSource.downloadRequest(entityId)
        }
    }

    override fun getToken(): String? {
        return authRepository.getToken()
    }
}
