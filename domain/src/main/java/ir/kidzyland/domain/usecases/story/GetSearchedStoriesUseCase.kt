package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetSearchedStoriesUseCase
@Inject
constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(pageSize: Int = 50, storyName: String) =
        iStoryRepository.getSearchedStories(pageSize, storyName)
}
