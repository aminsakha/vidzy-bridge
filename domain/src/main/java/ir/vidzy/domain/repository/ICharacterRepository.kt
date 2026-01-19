package ir.vidzy.domain.repository

import androidx.paging.PagingData
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface ICharacterRepository {

    /**
     * characters list
     */
    suspend fun getCollectionCharacter(page: Int, pageSize: Int): Result<List<Character>>

    /**
     * character data
     */
    suspend fun getCharacterDataList(
        characterName: String, page: Int, pageSize: Int = 50
    ): Result<List<Video>>

    fun getCharacterDataListPaging(
        characterName: String,
        pageSize: Int
    ): Flow<PagingData<Video>>
}