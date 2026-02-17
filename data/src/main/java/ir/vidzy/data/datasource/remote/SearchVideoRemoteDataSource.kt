package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.SearchApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchVideoRemoteDataSource @Inject constructor(
    private val searchApiService: SearchApiService
) {

    suspend fun searchVideo(
        searchText: String,
        page: Int,
        searchType: SearchType
    ): Result<List<Video>> {
        return when (searchType) {
            SearchType.Film -> searchFilm(page, searchText)
            SearchType.Serial -> searchSerial(page, searchText)
            else -> searchVideo(page, searchText)
        }
    }

    suspend fun searchSerial(page: Int, name: String): Result<List<Video>> =
        searchApiService
            .searchSerial(
                offset = calculateOffsetFromPageNum(page, 50),
                pageSize = 50,
                name = name
            ).mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound
            )

    suspend fun searchVideo(page: Int, name: String): Result<List<Video>> =
        searchApiService
            .searchForVideo(
                offset = calculateOffsetFromPageNum(page, 50),
                pageSize = 50,
                name = name
            ).mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound
            )

    suspend fun searchFilm(page: Int, name: String): Result<List<Video>> =
        searchApiService
            .searchFilm(
                offset = calculateOffsetFromPageNum(page, 50),
                pageSize = 50,
                name = name
            ).mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound
            )
}