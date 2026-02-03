package ir.vidzy.data.datasource.remote

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.source.paging.GetCharacterListPagingSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video
import javax.inject.Inject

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

    fun getCharacterDataListPaging(
        characterName: String, pageSize: Int
    ): Pager<Int, Video> = Pager(
        config = PagingConfig(
            pageSize = pageSize,
            initialLoadSize = pageSize,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            GetCharacterListPagingSource(
                api = characterApiService,
                charName = characterName
            )
        }
    )
}