package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface ISerialRepository {

    suspend fun getAllSerials(page: Int, pageSize: Int): Result<List<Video>>

    fun getAllSerialsPaging(pageSize: Int): Flow<PagingData<Video>>

    suspend fun getSeasonsOfSerialWithEpisodes(serialId: Long): Result<List<Season>>

    suspend fun getEpisodesOfSeason(seasonId: Long): Result<List<Video>>
}
