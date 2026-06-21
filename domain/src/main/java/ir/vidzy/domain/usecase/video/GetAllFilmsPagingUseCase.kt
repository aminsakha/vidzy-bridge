package ir.vidzy.domain.usecase.video

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetAllFilmsPagingUseCase @Inject constructor(private val repository: IVideoRepository) {
    operator fun invoke(pageSize: Int = 15): Flow<PagingData<Video>> {
        return repository.getAllFilmsPaging(pageSize)
    }
}
