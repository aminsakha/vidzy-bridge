package ir.vidzy.domain.usecase.search

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISearchVideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchVideoPagingUseCase @Inject constructor(private val repository: ISearchVideoRepository) {
    operator fun invoke(pageSize: Int = 15, name: String): Flow<PagingData<Video>> {
        return repository.searchForVideoPaging(pageSize, name)
    }
}