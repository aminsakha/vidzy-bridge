package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.SearchApiService
import ir.vidzy.data.extension.calculateOffsetFromPageNum
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.model.response.search.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchVideoRemoteDataSource
@Inject
constructor(private val searchApiService: SearchApiService) {

    suspend fun searchVideo(
        searchText: String,
        page: Int,
        pageSize: Int = 50,
        searchType: SearchType = SearchType.Home,
    ): Result<List<Video>> =
        searchApiService
            .search(
                offset = calculateOffsetFromPageNum(page, pageSize),
                size = pageSize,
                name = searchText,
                productType = searchType.toApiProductType(),
            )
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain() },
                emptyError = Error.NotFound,
                allowEmpty = page > 1,
            )

    private fun SearchType.toApiProductType(): String? =
        when (this) {
            SearchType.Serial -> "serial"
            SearchType.Film -> "film"
            SearchType.Home -> null
        }
}
