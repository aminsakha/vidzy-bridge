package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CharacterRemoteDataSource @Inject constructor(private val characterApiService: CharacterApiService) {

    suspend fun getCollectionCharacter(page: Int, pageSize: Int = 50): Result<List<Character>> =
        characterApiService
            .getCollectionCharacter(calculateOffsetFromPageNum(page), pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() }
            )

    suspend fun getCharacterDataList(
        characterName: String, page: Int, pageSize: Int = 50
    ): Result<List<Video>> =
        characterApiService
            .getCharacterDataList(characterName, calculateOffsetFromPageNum(page), pageSize)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() }
            )
}