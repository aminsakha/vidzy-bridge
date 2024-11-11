package ir.kidzyland.data.source

import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.mappers.toBody
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.RateStory
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.models.toInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource,
    private val cachedStoryDataSource: CachedStoryDataSource,
) {
    private val allDownloadedIds = arrayListOf<Long>()

    fun getToken(): String? {
        return if (!storyPreferences.isUserLoggedIn() && BuildConfig.FLAVOR == "playstore" || getGuestPlayRemainCount() > 0) {
            BuildConfig.GUEST_TOKEN
        } else {
            storyPreferences.userToken
        }
    }

    suspend fun refreshToken(): Result<String> =
        remoteStoryDataSource.refreshToken(storyPreferences)

    private fun getGuestPlayRemainCount(): Int {
        return storyPreferences.getGustPlayRemainCount()
    }

    /**
     * Get Stories list page by page
     * @param page page number
     */
    fun getAllStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            emit(
                when (
                    val result = remoteStoryDataSource.getAllStories(
                        storyPreferences.isUserLoggedIn(),
                        page = page,
                        pageSize = pageSize,
                        query = query,
                        tags = tags
                    )
                ) {
                    is Result.Success -> {
                        updateItemsDownloadState(result.data)
                        result
                    }

                    else ->
                        result
                }
            )
        }
    }

    /**
     * Get home page stories first cache
     */
    suspend fun getHomePageStories(): Result<List<SingleStory>> {
        return when (val cacheResult = cachedStoryDataSource.getHomePageStories()) {
            is Result.Success -> {
                remoteStoryDataSource.getHomePageStoriesFromServer()
                updateItemsDownloadState(cacheResult.data)
                cacheResult
            }

            else -> {
                remoteStoryDataSource.getHomePageStoriesFromServer()
            }
        }
    }

    /**
     * Get searched stories
     * @param page page number
     */
    suspend fun searchForStory(
        page: Int,
        name: String,
    ): Result<List<SingleStory>> {
        return when (val result = remoteStoryDataSource.searchForStory(page, name)) {
            is Result.Success -> {
                updateItemsDownloadState(result.data)
                result
            }

            is Result.Error -> result
        }
    }

    suspend fun getDownloadedStory(entityId: Long): SingleStory {
        return cachedStoryDataSource.getDownloadedStory(entityId).toDomain()
    }

    suspend fun getStory(entityId: Long): Result<SingleStory> {
        updateAllDownloadedIds()
        return when (
            val result = remoteStoryDataSource.getStory(
                storyPreferences.isUserLoggedIn(),
                entityId
            )
        ) {
            is Result.Success -> {
                if (allDownloadedIds.contains(result.data.entityId)) {
                    result.data.downloadState = DownloadState.DOWNLOAD_COMPLETED
                }
                result
            }

            is Result.Error -> result
        }
    }

    suspend fun registerStory(entityId: Long): Result<StreamItem> =
        remoteStoryDataSource.registerStory(entityId)

    suspend fun registerStoryHLS(entityId: Long) =
        remoteStoryDataSource.registerStoryHLS(entityId)

    suspend fun getSuggestedStories(
        storyId: Int,
        isLoggedIn: Boolean,
    ): Result<List<SingleStory>> =
        remoteStoryDataSource.getSuggestedStories(storyId, isLoggedIn)

    suspend fun getSuggestedStoriesForSearch(code: String?): Result<List<SingleStory>> =
        remoteStoryDataSource.getSuggestedStoriesForSearch(code)

    suspend fun createUserGameInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long,
    ): Result<Unit> =
        remoteStoryDataSource.createUserGameInfo(
            entityId,
            storyName,
            startTimeSeconds,
            endTimeSeconds,
            storyDurationTime
        )

    suspend fun getAllStoryDynamicTagTree(limitedCategories: List<String>?): Result<List<TagTree>> =
        remoteStoryDataSource.getAllStoryDynamicTagTree(limitedCategories)

    fun getAllSubmittedStories(
        page: Int,
        pageSize: Int,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            when (
                val result = remoteStoryDataSource.getAllSubmittedStories(
                    isLoggedIn = storyPreferences.isUserLoggedIn(),
                    page,
                    pageSize
                )
            ) {
                is Result.Success -> {
                    updateItemsDownloadState(result.data)
                    emit(result)
                }

                is Result.Error -> {
                    emit(result)
                }
            }
        }
    }

    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tags: List<String>?,
        tagTrees: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            if (page == 1) {
                when (val cachedData = cachedStoryDataSource.getAllProducts(tagTrees!![0])) {
                    is Result.Success -> {
                        updateItemsDownloadState(cachedData.data)
                        emit(Result.Success(cachedData.data))
                        remoteStoryDataSource.getAllProducts(name, page, pageSize, tags, tagTrees)
                    }

                    is Result.Error -> {
                        emit(
                            when (
                                val result = remoteStoryDataSource.getAllProducts(
                                    name,
                                    page,
                                    pageSize,
                                    tags,
                                    tagTrees
                                )
                            ) {
                                is Result.Success -> {
                                    updateItemsDownloadState(result.data)
                                    result
                                }

                                else ->
                                    result
                            }
                        )
                    }
                }
            } else {
                emit(
                    when (
                        val result = remoteStoryDataSource.getAllProducts(
                            name,
                            page,
                            pageSize,
                            tags,
                            tagTrees
                        )
                    ) {
                        is Result.Success -> {
                            updateItemsDownloadState(result.data)
                            result
                        }

                        else ->
                            result
                    }
                )
            }
        }
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        return remoteStoryDataSource.getAllBanners()
    }

    fun getQueryStories(code: String, category: String): Flow<Result<List<SingleStory>>> {
        return flow {
            when (val cachedData = cachedStoryDataSource.getAllProducts(category)) {
                is Result.Success -> {
                    updateItemsDownloadState(cachedData.data)
                    emit(cachedData)
                    remoteStoryDataSource.getQueryStories(code, category)
                }

                else -> {
                    when (val result = remoteStoryDataSource.getQueryStories(code, category)) {
                        is Result.Success -> {
                            updateItemsDownloadState(result.data)
                            emit(result)
                        }

                        is Result.Error -> {
                            emit(result)
                        }
                    }
                }
            }
        }
    }

    fun getAllCollection(): Flow<Result<List<Collection>>> {
        return flow {
            emit(remoteStoryDataSource.getAllCollectionByAuthStatus(isLoggedIn = storyPreferences.isUserLoggedIn()))
        }
    }

    fun getAllCollectionAudioStories(collectionId: Long): Flow<Result<List<SingleStory>>> {
        return flow {
            when (
                val result = remoteStoryDataSource.getAllCollectionAudioStories(
                    collectionId,
                    isLoggedIn = storyPreferences.isUserLoggedIn()
                )
            ) {
                is Result.Success -> {
                    updateItemsDownloadState(result.data)
                    emit(result)
                }

                is Result.Error -> {
                    emit(result)
                }
            }
        }
    }

    suspend fun saveDownloadingStory(singleStory: SingleStory) {
        return cachedStoryDataSource.saveDownloadedStory(singleStory)
    }

    fun updateDownloadStoryAsDownloaded(singleStory: SingleStory): Boolean {
        return cachedStoryDataSource.updateDownloadStoryAsDownloaded(
            singleStory.entityId,
            downloadedBytes = singleStory.size!!,
            singleStory.downloadState!!.toInt()
        )
    }

    fun updateAsIsDownloadingStory(singleStory: SingleStory): Boolean {
        return cachedStoryDataSource.updateAsIsDownloadingStory(singleStory)
    }

    fun updateAsPausedStory(singleStory: SingleStory): Boolean {
        singleStory.downloadState = DownloadState.IS_PAUSED
        return cachedStoryDataSource.updateDownloadStoryEntity(singleStory)
    }

    private fun updateAsHasErrorStory(singleStory: SingleStory): Boolean {
        singleStory.downloadState = DownloadState.HAS_ERROR
        return cachedStoryDataSource.updateDownloadStoryEntity(singleStory)
    }

    fun updateDownloadingStoryEntity(singleStory: SingleStory): Boolean {
        return cachedStoryDataSource.updateDownloadStoryEntity(singleStory)
    }

    fun getAllDownloadedStories(): Flow<List<SingleStory>> {
        return cachedStoryDataSource.getAllDownloadedStories()
    }

    fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
        return cachedStoryDataSource.updateStoryDownloadedBytes(entityId, downloadedBytes)
    }

    fun isStoryExist(entityId: Long): Boolean {
        return cachedStoryDataSource.isStoryExist(entityId)
    }

    suspend fun deleteDownloadedStory(singleStory: SingleStory): Boolean {
        return cachedStoryDataSource.deleteDownloadedStory(singleStory)
    }

    private suspend fun updateItemsDownloadState(stories: List<SingleStory>) {
        updateAllDownloadedIds()
        cachedStoryDataSource.checkItemsIsDownloaded(stories, allDownloadedIds)
    }

    private suspend fun updateAllDownloadedIds() {
        allDownloadedIds.clear()
        allDownloadedIds.addAll(cachedStoryDataSource.getAllDownloadedEntityIds())
    }

    suspend fun isStoryAllowedToDownload(): Boolean {
        return cachedStoryDataSource.isStoryAllowedToDownload(storyPreferences.freeDownloadLimitCount)
    }

    suspend fun cleanDownloadData() {
        cachedStoryDataSource.cleanDownloadData()
    }

    suspend fun checkStoryAllowedToDownload(): DownloadLicense {
        return DownloadLicense(
            cachedStoryDataSource.isStoryAllowedToDownload(storyPreferences.freeDownloadLimitCount),
            storyPreferences.freeDownloadLimitCount
        )
    }

    fun updateDownloadLimitCount(freeDownloadLimitCount: Int?) {
        if (freeDownloadLimitCount != null) {
            storyPreferences.freeDownloadLimitCount = freeDownloadLimitCount
        }
    }

    fun getFreeDownloadLimitCount(): Int {
        return storyPreferences.freeDownloadLimitCount
    }

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        if (timerCount != null) {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }

    fun getUserChangedSliderTimerCount(): Int {
        return storyPreferences.userChangedSliderWaitingTimerCount
    }

    suspend fun downloadStoryFile(
        story: SingleStory,
        downloadRange: Int,
        tryAgainCountLimit: Int,
    ): Flow<Result<DownloadResponse>> {
        Logger.d("DOWNLOAD", "Before flow Start")

        var allSize = story.downloadedBytes.toInt()
        var offset = allSize
        var range = downloadRange
        val storySize = story.size!!.toInt()
        var downloadRetryCounter = 0

        if (storySize.minus(allSize) < downloadRange) {
            range = storySize.minus(allSize)
        }

        return flow {
            Logger.d("DOWNLOAD", "flow Start")

            while (offset < storySize) {
                when (
                    val result = remoteStoryDataSource.getNewChunk(
                        story.downloadLink!!,
                        "$offset-$range"
                    )
                ) {
                    is Result.Success -> {
                        downloadRetryCounter = 0
                        allSize += result.data.size
                        Logger.d(
                            "DOWNLOAD",
                            "All Byte Arrays size  is : $allSize"
                        )
                        story.downloadedBytes = allSize.toLong()

                        if (story.downloadedBytes >= storySize.toLong()) {
                            story.downloadState = DownloadState.DOWNLOAD_COMPLETED
                            updateDownloadingStoryEntity(story)
                            Logger.d(
                                "DOWNLOAD",
                                "update story entity download is DOWNLOAD_COMPLETED !"
                            )
                            emit(
                                Result.Success(
                                    DownloadResponse(
                                        story,
                                        result.data
                                    )
                                )
                            )

                            break
                        }

                        if (storySize.minus(allSize) < downloadRange) {
                            range = storySize.minus(allSize)
                        }
                        offset += range

                        story.downloadState = DownloadState.IS_DOWNLOADING
                        updateDownloadingStoryEntity(story)
                        Logger.d(
                            "DOWNLOAD",
                            "update story entity download is IS_DOWNLOADING !"
                        )

                        emit(
                            Result.Success(
                                DownloadResponse(
                                    story,
                                    result.data
                                )
                            )
                        )
                    }

                    is Result.Error -> {
                        updateAsPausedStory(story)
                        Logger.d("DOWNLOAD", "DownLOAD FAILED dataSource")
                        when (result.error) {
                            Error.TokenExpired -> {
                                when (val resultToken = refreshToken()) {
                                    is Result.Success -> {
                                        continue
                                    }

                                    else -> {
                                        emit(Result.Error(Error.Unknown))
                                        break
                                    }
                                }
                            }

                            Error.NotFound,
                            Error.Unknown,
                            -> {
                            }

                            else -> {
                            }
                        }

                        delay(2000)
                        downloadRetryCounter += 1
                        Logger.d("DOWNLOAD", "DownLOAD Counter = $downloadRetryCounter ")

                        if (downloadRetryCounter <= tryAgainCountLimit) {
                            continue
                        } else {
                            updateAsPausedStory(story)
                            emit(Result.Error(result.error))
                            break
                        }
                    }
                }
            }
        }
    }

    suspend fun rateStory(storyBody: RateStory): Result<Boolean> {
        return remoteStoryDataSource.rateStory(storyBody.toBody())
    }

    suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport> {
        return remoteStoryDataSource.getRatingReportByStoryId(storyId)
    }
}
