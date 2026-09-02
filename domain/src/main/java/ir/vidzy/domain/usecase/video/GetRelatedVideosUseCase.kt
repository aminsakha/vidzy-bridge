package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetRelatedVideosUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(videoId: Long, page: Int): Result<List<Video>> {
        return repository.getRelatedVideos(videoId, page)
    }
}
