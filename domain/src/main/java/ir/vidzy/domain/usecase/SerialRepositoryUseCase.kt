package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class SerialRepositoryUseCase @Inject constructor(private val iSerialRepository: ISerialRepository) {

    suspend fun getAllSerials(page: Int, pageSize: Int = 30) = iSerialRepository.getAllSerials(page, pageSize)

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long) = iSerialRepository.getSeasonsOfSerialWithEpisodes(serialId)

    suspend fun getRelatedEpisodes(seasonId: Long, episodeId: Long) = iSerialRepository.getRelatedEpisodes(seasonId, episodeId)
}