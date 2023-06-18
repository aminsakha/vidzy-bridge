package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.util.DownloadListener
import kotlinx.coroutines.flow.Flow
import java.io.File

interface IStoryRepository {

    /**
     * Token
     */
    fun getToken(): String?

    suspend fun refreshToken(): Result<String>

    suspend fun createUserStoryInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long
    ): Result<Unit>

    suspend fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<SingleStory>>


    suspend fun getHomePageStories(): Result<List<SingleStory>>

    //suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun searchForStory(page: Int, storyName: String): Result<List<SingleStory>>


    suspend fun getSingleStory(entityId: Long): Result<SingleStory>

    suspend fun registerStory(entityId: Long): Result<StreamItem>

    suspend fun getSuggestedStories(): Result<List<SingleStory>>

    fun canPlayStory(): Boolean

    //suspend fun downloadStoryFile(storyId: Int): Result<StoryAudioFile>

    suspend fun getAllStoryDynamicTagTree(): Result<List<TagTree>>

    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tags: List<String>?,
        tagTrees: List<String>?
    ): Flow<Result<List<SingleStory>>>

    suspend fun getSliders(): Result<List<Banner>>

    fun getQueryStories(
        code: String, category: String
    ): Flow<Result<List<SingleStory>>>

    fun getAllCollectionAudioStories(
        collectionId: Long
    ): Flow<Result<List<SingleStory>>>

    fun getAllCollections(
    ): Flow<Result<List<Collection>>>

    fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean

//    fun updateDownloadStoryAsDownloaded(singleStory: SingleStory): Boolean

//    fun updateAsPausedStory(singleStory: SingleStory): Boolean

//    fun getNextDownloadingStory(): SingleStory?

    fun getAllDownloadedStories(): Flow<List<SingleStory>>

    fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean

    fun isStoryExist(entityId: Long): Boolean

    suspend fun saveDownloadingStory(singleStory: SingleStory)

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean

    suspend fun isStoryAllowedToDownload(): Boolean

    suspend fun checkStoryAllowedToDownload(): DownloadLicense

    suspend fun cleanDownloadData()

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?)

    fun getFreeDownloadLimitCount(): Int

//    suspend fun getNewChunk(url: String, range: String): Result<ByteArray>
    fun downloadStoryFile(
        file: File, singleStory: SingleStory, downloadRange: Int,
        tryAgainCount: Int,
        downloadListener: DownloadListener
    )


    //Flow
//    suspend fun downloadStoryFile(
//        file: File, singleStory: SingleStory, downloadRange: Int,
//        tryAgainCount: Int,
//    ): Flow<Result<List<DownloadResponse>>>
}