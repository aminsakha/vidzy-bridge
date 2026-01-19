package ir.vidzy.data.repository

import androidx.paging.PagingData
import ir.vidzy.data.source.SerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISerialRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SerialRepository @Inject constructor(private val serialDataSource: SerialDataSource) :
    ISerialRepository {

    override suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return serialDataSource.getAllSerials(page, pageSize)
    }

    override fun getAllSerialsPaging(pageSize: Int): Flow<PagingData<Serial>> =
        serialDataSource.getAllSerialsPaging(pageSize)

    override suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> {
        return serialDataSource.getSeasonsOfSerialWithEpisodes(serialId)
    }

    override suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>> {
        return serialDataSource.getEpisodesOfSeason(seasonId)
    }

    override suspend fun searchSerial(page: Int, name: String): Result<List<Serial>> =
        serialDataSource.searchSerial(page, name)

}