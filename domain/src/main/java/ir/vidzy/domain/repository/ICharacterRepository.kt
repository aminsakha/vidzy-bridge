package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character

interface ICharacterRepository {

    /**
     * character
     */
    suspend fun getCollectionCharacter(page: Int, pageSize: Int): Result<List<Character>>
}