package ir.vidzy.domain.usecase.video

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVideoListByTagPagingUseCase @Inject constructor(
    private val videoRepository: IVideoRepository
) {
    operator fun invoke(
        tags: List<String>,
        pageSize: Int = 30
    ): Flow<PagingData<Video>> = videoRepository.getVideoListByTagPaging(tags, pageSize)
}
