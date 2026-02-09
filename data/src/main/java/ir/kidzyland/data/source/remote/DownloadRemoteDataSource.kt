package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DownloadRemoteDataSource @Inject constructor(
    private val downloadApiService: DownloadApiService
) {

    suspend fun downloadRequest(entityId: Long): Result<Boolean> {
        return downloadApiService.downloadRequest(entityId).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it },
        )
    }
}
