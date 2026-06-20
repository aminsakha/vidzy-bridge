package ir.vidzy.domain.usecase.search

import androidx.paging.PagingData
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class SearchVideoPagingUseCase @Inject constructor(private val repository: ISearchVideoRepository) {
    operator fun invoke(
        pageSize: Int = 15,
        name: String,
        searchType: SearchType = SearchType.Home,
        stopAfterFirstPage: Boolean = false,
        initialPage: Int = 1,
    ): Flow<PagingData<Video>> {
        return repository.searchForVideoPaging(
            pageSize = pageSize,
            name = name,
            searchType = searchType,
            stopAfterFirstPage = stopAfterFirstPage,
            initialPage = initialPage,
        )
    }
}
