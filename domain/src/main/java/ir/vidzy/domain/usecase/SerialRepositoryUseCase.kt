package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class SerialRepositoryUseCase @Inject constructor(private val iSerialRepository: ISerialRepository) {

    suspend fun getAllSerials(page: Int, pageSize: Int = 30) = iSerialRepository.getAllSerials(page, pageSize)

    suspend fun getSeasonsOfSerial(serialId: Long) = iSerialRepository.getSeasonsOfSerial(serialId)

    suspend fun getEpisodesOfSeason(seasonId: Long) = iSerialRepository.getEpisodesOfSeason(seasonId)
}