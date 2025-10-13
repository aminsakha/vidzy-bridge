package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {


    suspend fun searchForStory(page: Int, pageSize: Int, storyName: String) =
        iStoryRepository.searchForStory(page, pageSize, storyName)

    suspend fun getSingleStory(entityId: Long) = iStoryRepository.getSingleStory(entityId)

    suspend fun getSuggestedStories(storyId: Long) =
        iStoryRepository.getSuggestedStories(storyId)

    suspend fun getSuggestedStoriesForSearch() =
        iStoryRepository.getSuggestedStoriesForSearch()

    suspend fun getAllStoryDynamicTagTree(
        limitedCategories: List<String>? = null,
    ) = iStoryRepository.getAllStoryDynamicTagTree(limitedCategories)

    fun getAllProductsOfCategory(
        tagTreeCode: Long,
        page: Int,
        pageSize: Int = 50,
    ) =
        iStoryRepository.getAllProductsOfCategory(tagTreeCode, page, pageSize)

    suspend fun getBanners() = iStoryRepository.getBanners()

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        iStoryRepository.updateUserChangedSliderTimerCount(timerCount)
    }

    fun getUserChangedSliderTimerCount(): Int {
        return iStoryRepository.getUserChangedSliderTimerCount()
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return iStoryRepository.rateStory(postId, rate)
    }
}