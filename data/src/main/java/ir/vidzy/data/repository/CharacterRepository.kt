package ir.vidzy.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import ir.vidzy.data.datasource.paging.GetCharacterListPagingDataSource
import ir.vidzy.data.datasource.remote.CharacterRemoteDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ICharacterRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class CharacterRepository
@Inject
constructor(private val characterRemoteDataSource: CharacterRemoteDataSource) :
    ICharacterRepository {
    override suspend fun getCollectionCharacter(page: Int, pageSize: Int): Result<List<Character>> {
        return characterRemoteDataSource.getCollectionCharacter(page, pageSize)
    }

    override suspend fun getCharacterDataList(
        characterName: String,
        page: Int,
        pageSize: Int,
    ): Result<List<Video>> {
        return characterRemoteDataSource.getCharacterDataList(characterName, page, pageSize)
    }

    override fun getCharacterDataListPaging(
        characterName: String,
        pageSize: Int,
    ): Flow<PagingData<Video>> =
        Pager(
            config =
                PagingConfig(
                    pageSize = pageSize,
                    initialLoadSize = pageSize,
                    enablePlaceholders = false,
                ),
            pagingSourceFactory = {
                GetCharacterListPagingDataSource(characterRemoteDataSource, characterName)
            },
        )
            .flow
}
