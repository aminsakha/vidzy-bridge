package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class UserCanWatchUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(entityId: Long, flavor: String): Result<Boolean> {
        return repository.userCanWatch(entityId, flavor)
    }
}
