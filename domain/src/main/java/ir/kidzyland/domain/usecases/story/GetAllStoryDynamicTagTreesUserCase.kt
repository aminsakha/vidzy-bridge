package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetAllStoryDynamicTagTreesUserCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(
        limitedCategories: List<String>? = null,
    ) = iStoryRepository.getAllStoryDynamicTagTree(limitedCategories)

}
