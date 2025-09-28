package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class MediaPlayBackRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    /**
     * Token
     */
    fun getToken(): String? = iStoryRepository.getToken()

    suspend fun refreshToken() = iStoryRepository.refreshToken()

    /**
     * register hls story
     */
    suspend fun registerStoryHLS(entityId: Long) = iStoryRepository.registerStoryHLS(entityId)


}