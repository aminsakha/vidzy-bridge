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

    override suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>> {
        return serialDataSource.getSeasonsOfSerialWithEpisodes(serialId)
    }

    override suspend fun getRelatedEpisodes(
        seasonId: Long,
        episodeId: Long
    ): Result<List<Episode>> {
        TODO("Not yet implemented")
    }

}