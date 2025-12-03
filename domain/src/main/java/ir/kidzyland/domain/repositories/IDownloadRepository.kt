package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result

interface IDownloadRepository {

    suspend fun downloadRequest(entityId: Long): Result<Boolean>

    fun getToken(): String?


}