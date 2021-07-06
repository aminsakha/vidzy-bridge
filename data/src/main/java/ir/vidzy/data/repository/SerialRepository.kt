package ir.vidzy.data.repository

import ir.vidzy.data.source.SerialDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Episode
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class SerialRepository @Inject constructor(private val serialDataSource: SerialDataSource) : ISerialRepository {

    override suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>> {
        return serialDataSource.getAllSerials(page, pageSize)
    }

    override suspend fun getSeasonsOfSerial(serialId: Long): Result<List<Season>> {
        TODO("Not yet implemented")
    }

    override suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Episode>> {
        TODO("Not yet implemented")
    }
}