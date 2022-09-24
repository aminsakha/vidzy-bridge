package ir.vidzy.data.repository

import ir.vidzy.data.source.CharacterDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ICharacterRepository
import javax.inject.Inject

class CharacterRepository @Inject constructor(private val characterDataSource: CharacterDataSource) :
    ICharacterRepository {
    override suspend fun getCollectionCharacter(page: Int, pageSize: Int): Result<List<Character>> {
        return characterDataSource.getCollectionCharacter(page, pageSize)
    }

    override suspend fun getCharacterDataList(
        characterName: String, page: Int, pageSize: Int
    ): Result<List<Video>> {
        return characterDataSource.getCharacterDataList(characterName, page, pageSize)
    }
}