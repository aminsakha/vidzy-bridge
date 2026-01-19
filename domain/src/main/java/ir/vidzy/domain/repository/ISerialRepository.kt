package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Serial
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface ISerialRepository {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Serial>>

    fun getAllSerialsPaging(pageSize: Int): Flow<PagingData<Serial>>

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>>

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>>

    suspend fun searchSerial(page: Int, name: String): Result<List<Serial>>

}