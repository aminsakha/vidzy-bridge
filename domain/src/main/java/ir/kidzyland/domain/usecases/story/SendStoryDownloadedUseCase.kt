package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class SendStoryDownloadedUseCase
@Inject
constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(entityId: Long) = iStoryRepository.sendDownloaded(entityId)
}
