package ir.vidzy.data.source

import androidx.paging.Pager
import androidx.paging.PagingConfig
import ir.vidzy.data.api.CharacterApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.source.paging.GetCharacterListPagingSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Character
import ir.vidzy.domain.model.Video
import javax.inject.Inject

class CharacterDataSource @Inject constructor(
    private val characterApiService: CharacterApiService
) {

    suspend fun getCollectionCharacter(page: Int, pageSize: Int = 50): Result<List<Character>> {
        return when (val response = characterApiService.getCollectionCharacter(
            calculateOffsetFromPageNum(page),
            pageSize
        )) {
            is NetworkResponse.Success -> {
                if (response.body.result != null) {
                    if (!response.body.result.isNullOrEmpty()) {
                        return Result.Success(response.body.result.map { characterItem -> characterItem.toDomain() })
                    }
                }
                Result.Error(Error.Internet)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }

        }
    }

    private fun calculateOffsetFromPageNum(page: Int, pageSize: Int = 50): Int {
        return if (page - 1 == 0) {
            0
        } else {
            (page - 1) * pageSize
        }
    }

    suspend fun getCharacterDataList(
        characterName: String, page: Int, pageSize: Int = 50
    ): Result<List<Video>> {
        return when (val response = characterApiService.getCharacterDataList(
            characterName, calculateOffsetFromPageNum(page),
            pageSize
        )) {
            is NetworkResponse.Success -> {
                if (response.body.result != null) {
                    if (!response.body.result.isNullOrEmpty()) {
                        return Result.Success(response.body.result.map { item ->
                            item.toDomain()
                        })
                    }
                }
                Result.Error(Error.NotFound)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }

        }
    }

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