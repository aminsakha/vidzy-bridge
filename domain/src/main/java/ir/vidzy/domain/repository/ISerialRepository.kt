package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial

interface ISerialRepository {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>>

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>>

}