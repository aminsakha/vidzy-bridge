package ir.vidzy.domain.usecase.video

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetRelatedVideosPagingUseCase @Inject constructor(private val repository: IVideoRepository) {
    operator fun invoke(videoId: Long, pageSize: Int = 8): Flow<PagingData<Video>> {
        return repository.getRelatedVideosPaging(videoId, pageSize)
    }
}
