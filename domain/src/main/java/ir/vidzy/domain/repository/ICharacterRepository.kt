package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video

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
}