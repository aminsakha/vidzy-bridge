package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetSuggestedStoriesUsecase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(storyId: Long) = iStoryRepository.getSuggestedStories(storyId)
}
