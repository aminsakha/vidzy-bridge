package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.repositories.IStoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    /**
     * Token
     */
    fun getToken(): String? = iStoryRepository.getToken()

    suspend fun refreshToken() = iStoryRepository.refreshToken()

    suspend fun createUserStoryInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long,
    ) =
        iStoryRepository.createUserStoryInfo(
            entityId,
            storyName,
            startTimeSeconds,
            endTimeSeconds,
            storyDurationTime
        )

    fun getAllAudioStories(page: Int, pageSize: Int, query: String?, tags: List<String>?) =
        iStoryRepository.getAllAudioStories(page, pageSize, query, tags)

    suspend fun getHomePageStories() =
        iStoryRepository.getHomePageStories()

    // suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun searchForStory(page: Int, pageSize: Int, storyName: String) =
        iStoryRepository.searchForStory(page, pageSize, storyName)

    suspend fun getSingleStory(entityId: Long) = iStoryRepository.getSingleStory(entityId)

    suspend fun registerStory(entityId: Long) = iStoryRepository.registerStory(entityId)

    suspend fun registerStoryHLS(entityId: Long) = iStoryRepository.registerStoryHLS(entityId)

    suspend fun getSuggestedStories(storyId: Int) =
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

    suspend fun saveDownloadingStory(singleStory: SingleStory) {
        iStoryRepository.saveDownloadingStory(singleStory)
    }

    fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean =
        iStoryRepository.updateAsIsDownloadingStory(singleStory)

    fun updateAsPausedStory(singleStory: SingleStory): Boolean =
        iStoryRepository.updateAsPausedStory(singleStory)

    operator fun invoke(): Flow<List<SingleStory>> =
        iStoryRepository.getAllDownloadedStories()

    fun isStoryExist(entityId: Long): Boolean = iStoryRepository.isStoryExist(entityId)

    fun isDownloadedStory(entityId: Long): Boolean = iStoryRepository.isDownloadedStory(entityId)

    suspend fun checkStoryAllowedToDownload(): DownloadLicense {
        return iStoryRepository.checkStoryAllowedToDownload()
    }

    suspend fun deleteDownloadedStory(story: SingleStory): Boolean {
        return iStoryRepository.deleteDownloadedStory(story)
    }

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        iStoryRepository.updateDownloadLimitCount(freeDownloadLimitCount)
    }

    fun getFreeDownloadLimitCount(): Int {
        return iStoryRepository.getFreeDownloadLimitCount()
    }

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        iStoryRepository.updateUserChangedSliderTimerCount(timerCount)
    }

    fun getUserChangedSliderTimerCount(): Int {
        return iStoryRepository.getUserChangedSliderTimerCount()
    }

    suspend fun downloadStoryFile(
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int,
    ): Flow<Result<DownloadResponse>> {
        return iStoryRepository.downloadStoryFile(singleStory, downloadRange, tryAgainCount)
    }

    suspend fun getDownloadedStory(entityId: Long): SingleStory {
        return iStoryRepository.getDownloadedStory(entityId)
    }

    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return iStoryRepository.rateStory(postId, rate)
    }

    suspend fun getRateStoryReport(storyId: Long): Result<StoryRateReport> {
        return iStoryRepository.getRatingReportByStoryId(storyId)
    }
}