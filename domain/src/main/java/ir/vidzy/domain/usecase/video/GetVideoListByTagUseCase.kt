package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetVideoListByTagUseCase @Inject constructor(
    private val videoRepository: IVideoRepository
) {
    suspend operator fun invoke(
        tags: List<String>,
        page: Int,
        pageSize: Int = 50
    ): Result<List<Video>> = videoRepository.getVideoListByTag(tags, page, pageSize)
}
