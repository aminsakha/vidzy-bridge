package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class LikeProductToggleActionUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(postId: Long, isLiked: Boolean): Result<Unit> {
        return repository.likeProductToggleAction(postId, isLiked)
    }
}
