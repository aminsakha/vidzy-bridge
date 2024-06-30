package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class SerialRepositoryUseCase @Inject constructor(private val iSerialRepository: ISerialRepository) {

    suspend fun getAllSerials(page: Int, pageSize: Int = 100) =
        iSerialRepository.getAllSerials(page, pageSize)

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long) =
        iSerialRepository.getSeasonsOfSerialWithEpisodes(serialId)

    suspend fun getEpisodesOfSeason(seasonId: Long) =
        iSerialRepository.getEpisodesOfSeason(seasonId)

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> =
        iSerialRepository.searchSerial(page, name)

}