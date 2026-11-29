package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetMostFavoriteStoriesUseCase @Inject constructor(private val repository: IStoryRepository) {
    suspend operator fun invoke(offset: Int, size: Int) = repository.getMostFavoriteStories(offset, size)
}
