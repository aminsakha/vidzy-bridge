package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {


    suspend fun getSearchedStories(pageSize: Int = 50, storyName: String) =
        iStoryRepository.getSearchedStories(pageSize, storyName)

    suspend fun getAllStoryDynamicTagTree(
        limitedCategories: List<String>? = null,
    ) = iStoryRepository.getAllStoryDynamicTagTree(limitedCategories)

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int = 50,
    ) =
        iStoryRepository.getAllProductsOfCategory(tagTreeCode, pageSize)

    suspend fun getBanners() = iStoryRepository.getBanners()
}
