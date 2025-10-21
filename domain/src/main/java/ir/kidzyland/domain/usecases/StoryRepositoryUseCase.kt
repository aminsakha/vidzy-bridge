package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {


    suspend fun getSearchedStories( pageSize: Int = 50, storyName: String) =
        iStoryRepository.getSearchedStories( pageSize, storyName)

    suspend fun getSingleStory(entityId: Long) = iStoryRepository.getSingleStory(entityId)

    suspend fun getSuggestedStories(storyId: Long) =
        iStoryRepository.getSuggestedStories(storyId)

    suspend fun getAllStoryDynamicTagTree(
        limitedCategories: List<String>? = null,
    ) = iStoryRepository.getAllStoryDynamicTagTree(limitedCategories)

    suspend fun getAllProductsOfCategory(
        tagTreeCode: Long,
        pageSize: Int = 50,
    ) =
        iStoryRepository.getAllProductsOfCategory(tagTreeCode, pageSize)

    suspend fun getBanners() = iStoryRepository.getBanners()


    fun getUserChangedSliderTimerCount(): Int {
        return iStoryRepository.getUserChangedSliderTimerCount()
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return iStoryRepository.rateStory(postId, rate)
    }
}