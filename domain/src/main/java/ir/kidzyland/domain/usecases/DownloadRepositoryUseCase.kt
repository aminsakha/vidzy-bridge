package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IDownloadRepository
import javax.inject.Inject

class DownloadRepositoryUseCase @Inject constructor(private val iDownloadRepository: IDownloadRepository) {

    fun getToken() = iDownloadRepository.getToken()

    suspend fun downloadRequest(entityId: Long): Any {
        return iDownloadRepository.downloadRequest(entityId)
    }


}