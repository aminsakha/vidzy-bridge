package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.HLSItem
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetHLSUrlUsecase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(entityId: Long): Result<HLSItem> {
        return iStoryRepository.registerStoryHLS(entityId)
    }
}
