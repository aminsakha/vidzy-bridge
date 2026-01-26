package ir.vidzy.domain.usecase.search

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.SearchType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import javax.inject.Inject

class SearchVideoUseCase @Inject constructor(private val repository: ISearchVideoRepository) {
    suspend operator fun invoke(
        searchText: String,
        page: Int,
        type: SearchType
    ): Result<List<Video>> {
        return repository.searchVideo(searchText, page, type)
    }
}