package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.DownloadDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IDownloadRepository
import javax.inject.Inject

class DownloadRepository @Inject constructor(private val downloadDataSource: DownloadDataSource) :
    IDownloadRepository {

    override suspend fun downloadRequest(
        entityId: Long
    ): Result<Boolean> {
        return downloadDataSource.downloadRequest(entityId)
    }

    override fun getToken(): String? {
        return downloadDataSource.getToken()
    }
}