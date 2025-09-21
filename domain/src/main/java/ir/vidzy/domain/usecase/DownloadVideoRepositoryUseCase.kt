package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class DownloadVideoRepositoryUseCase @Inject constructor(private val iVideoRepository: IVideoRepository) {

    /**
     * Token
     */
    fun getToken(): String? = iVideoRepository.getToken()

    suspend fun refreshToken(): Result<String> = iVideoRepository.refreshToken()

    /**
     * Download
     */

    suspend fun downloadRequest(entityId: Long, marketType: String) =
        iVideoRepository.downloadRequest(entityId, marketType)

    suspend fun publishDownloadEvent(entityId: Long) =
        iVideoRepository.publishDownloadEvent(entityId)
}