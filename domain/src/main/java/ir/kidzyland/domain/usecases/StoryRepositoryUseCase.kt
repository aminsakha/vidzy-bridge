package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.IStoryRepository
import ir.kidzyland.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow
import ir.kidzyland.domain.base.Result
import java.io.File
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
        storyDurationTime: Long
    ) =
        iStoryRepository.createUserStoryInfo(
            entityId, storyName, startTimeSeconds, endTimeSeconds, storyDurationTime
        )


    suspend fun getAllAudioStories(page: Int, pageSize: Int, query: String?, tags: List<String>?) =
        iStoryRepository.getAllAudioStories(page, pageSize, query, tags)


    suspend fun getHomePageStories() =
        iStoryRepository.getHomePageStories()

    //suspend fun getAllInteractiveStories(): Result<List<>>


    suspend fun searchForStory(page: Int, storyName: String) =
        iStoryRepository.searchForStory(page, storyName)


    suspend fun getSingleStory(entityId: Long) = iStoryRepository.getSingleStory(entityId)

    suspend fun registerStory(entityId: Long) = iStoryRepository.registerStory(entityId)

    suspend fun getSuggestedStories() = iStoryRepository.getSuggestedStories()

    fun canPlayStory() = iStoryRepository.canPlayStory()

    suspend fun getAllStoryDynamicTagTree() = iStoryRepository.getAllStoryDynamicTagTree()

    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tags: List<String>?,
        tagTrees: List<String>?
    ) = iStoryRepository.getAllProducts(name, page, pageSize, tags, tagTrees)

    fun getQueryStories(code: String, category: String) =
        iStoryRepository.getQueryStories(code, category)

    fun getAllCollectionAudioStories(collectionId: Long) =
        iStoryRepository.getAllCollectionAudioStories(collectionId)

    fun getAllCollections() = iStoryRepository.getAllCollections()

    suspend fun getSliders() = iStoryRepository.getSliders()

    suspend fun saveDownloadingStory(singleStory: SingleStory) {
        iStoryRepository.saveDownloadingStory(singleStory)
    }

    fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean =
        iStoryRepository.updateAsIsDownloadingStory(singleStory)

    //    fun updateDownloadStoryAsDownloaded(singleStory: SingleStory): Boolean =
//        iStoryRepository.updateDownloadStoryAsDownloaded(singleStory)
//
//    fun updateAsErrorStory(singleStory: SingleStory): Boolean =
//        iStoryRepository.updateAsPausedStory(singleStory)
//
//    fun getNextDownloadingStory(): SingleStory? = iStoryRepository.getNextDownloadingStory()
//
//    fun updateAsPausedStory(singleStory: SingleStory) =
//        iStoryRepository.updateAsPausedStory(singleStory)

    operator fun invoke(): Flow<List<SingleStory>> =
        iStoryRepository.getAllDownloadedStories()

    fun isStoryExist(entityId: Long): Boolean = iStoryRepository.isStoryExist(entityId)

    suspend fun checkStoryAllowedToDownload(): DownloadLicense {
        return iStoryRepository.checkStoryAllowedToDownload()
    }

    suspend fun deleteDownloadedStory(story: SingleStory): Boolean {
        return iStoryRepository.deleteDownloadedStory(story)
    }

    suspend fun cleanDownloadData() {
        iStoryRepository.cleanDownloadData()
    }

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        iStoryRepository.updateDownloadLimitCount(freeDownloadLimitCount)
    }

    fun getFreeDownloadLimitCount(): Int {
        return iStoryRepository.getFreeDownloadLimitCount()
    }

    fun downloadStoryFile(
        file: File,
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int,
        downloadListener: DownloadListener
    ) {
        iStoryRepository.downloadStoryFile(
            file,
            singleStory,
            downloadRange,
            tryAgainCount,
            downloadListener
        )
    }


    //flow

    suspend fun downloadStoryFile(
        file: File,
        singleStory: SingleStory,
        downloadRange: Int,
        tryAgainCount: Int
    ): Flow<Result<DownloadResponse>> {
      return  iStoryRepository.downloadStoryFile(file, singleStory, downloadRange, tryAgainCount)
    }

}