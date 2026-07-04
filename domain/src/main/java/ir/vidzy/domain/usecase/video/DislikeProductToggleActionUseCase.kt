package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class DislikeProductToggleActionUseCase
@Inject
constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(postId: Long, isDisliked: Boolean): Result<Unit> {
        return repository.dislikeProductToggleAction(postId, isDisliked)
    }
}
