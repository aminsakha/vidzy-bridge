package ir.vidzy.domain.usecase

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.repository.ISerialRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SerialRepositoryUseCase @Inject constructor(private val iSerialRepository: ISerialRepository) {

    suspend fun getAllSerials(page: Int, pageSize: Int = 100) =
        iSerialRepository.getAllSerials(page, pageSize)

    fun getAllSerialsPaging(pageSize: Int = 15): Flow<PagingData<Serial>> =
        iSerialRepository.getAllSerialsPaging(pageSize)

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long) =
        iSerialRepository.getSeasonsOfSerialWithEpisodes(serialId)

    suspend fun getEpisodesOfSeason(seasonId: Long) =
        iSerialRepository.getEpisodesOfSeason(seasonId)

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> =
        iSerialRepository.searchSerial(page, name)

}