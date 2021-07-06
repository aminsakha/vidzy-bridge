package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Episode
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial

interface ISerialRepository {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>>

    suspend fun getSeasonsOfSerial(serialId: Long): Result<List<Season>>

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Episode>>

}