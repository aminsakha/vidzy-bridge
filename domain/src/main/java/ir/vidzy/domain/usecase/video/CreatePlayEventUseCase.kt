package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class CreatePlayEventUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(entityId: Long, postId: Long) {
        repository.createPlayEvent(entityId, postId)
    }
}
