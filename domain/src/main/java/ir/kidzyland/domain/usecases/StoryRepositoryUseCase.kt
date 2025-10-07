package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    /**
     * Token
     */

    fun getAllAudioStories(page: Int, pageSize: Int, query: String?, tags: List<String>?) =
        iStoryRepository.getAllAudioStories(page, pageSize, query, tags)

    suspend fun getHomePageStories() =
        iStoryRepository.getHomePageStories()

    // suspend fun getAllInteractiveStories(): Result<List<>>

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

    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ) = iStoryRepository.getAllProducts(name, page, pageSize, tagTrees)

    fun getQueryStories(code: String, category: String) =
        iStoryRepository.getQueryStories(code, category)

    fun getAllCollectionAudioStories(collectionId: Long) =
        iStoryRepository.getAllCollectionAudioStories(collectionId)

    fun getAllProductsOfCategory(
        categoryName: String,
        page: Int,
        pageSize: Int = 50,
    ) =
        iStoryRepository.getAllProductsOfCategory(categoryName, page, pageSize)

    fun getAllSubmittedStories(
        page: Int,
        pageSize: Int,
    ) = iStoryRepository.getAllSubmittedStories(page, pageSize)

    fun getAllCollections() = iStoryRepository.getAllCollections()

    suspend fun getBanners(type: BannerType) = iStoryRepository.getBanners(type)

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        iStoryRepository.updateUserChangedSliderTimerCount(timerCount)
    }

    fun getUserChangedSliderTimerCount(): Int {
        return iStoryRepository.getUserChangedSliderTimerCount()
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return iStoryRepository.rateStory(postId, rate)
    }

    suspend fun getRateStoryReport(storyId: Long): Result<StoryRateReport> {
        return iStoryRepository.getRatingReportByStoryId(storyId)
    }
}