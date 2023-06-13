package ir.kidzyland.data.source

import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.models.toInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource,
    private val cachedStoryDataSource: CachedStoryDataSource
) {
    private val allDownloadedIds = arrayListOf<Long>()

    fun getToken(): String? {
        return if (!storyPreferences.isUserLoggedIn() && BuildConfig.FLAVOR == "playstore")
            BuildConfig.GUEST_TOKEN
        else
            storyPreferences.userToken
    }

    suspend fun refreshToken(): Result<String> =
        remoteStoryDataSource.refreshToken(storyPreferences)


    /**
     * Get Stories list page by page
     * @param page page number
     */
    suspend fun getStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<SingleStory>> {

        return when (val result = remoteStoryDataSource.getStories(
            storyPreferences.isUserLoggedIn(),
            page = page,
            pageSize = pageSize,
            query = query,
            tags = tags
        )) {
            is Result.Success -> {
                updateItemsDownloadState(result.data)
                result
            }

            else -> result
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
        page: Int, name: String
    ): Result<List<SingleStory>> {
        return when (val result = remoteStoryDataSource.searchForStory(page, name)) {
            is Result.Success -> {
                updateItemsDownloadState(result.data)
                result
            }

            is Result.Error -> result
        }
    }


    suspend fun getStory(entityId: Long): Result<SingleStory> {
        updateAllDownloadedIds()
        return when (val result = remoteStoryDataSource.getStory(
            storyPreferences.isUserLoggedIn(), entityId
        )) {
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

    suspend fun getSuggestedStories(): Result<List<SingleStory>> =

        remoteStoryDataSource.getSuggestedStories()

    suspend fun createUserGameInfo(
        entityId: Long,
        storyName: String,
        startTimeSeconds: Long,
        endTimeSeconds: Long,
        storyDurationTime: Long
    ): Result<Unit> =
        remoteStoryDataSource.createUserGameInfo(
            entityId,
            storyName,
            startTimeSeconds,
            endTimeSeconds,
            storyDurationTime
        )

    fun canPlayStory(): Boolean {
        return if (BuildConfig.FLAVOR == "playstore") {
            true
        } else storyPreferences.isUserLoggedIn()
    }

    suspend fun getAllStoryDynamicTagTree(): Result<List<TagTree>> =
        remoteStoryDataSource.getAllStoryDynamicTagTree()

    fun getAllProducts(
        name: String?,
        page: Int,
        pageSize: Int,
        tags: List<String>?,
        tagTrees: List<String>?
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            if (page == 1) {
                when (val cachedData = cachedStoryDataSource.getAllProducts(tagTrees!![0])) {
                    is Result.Success -> {
                        updateItemsDownloadState(cachedData.data)
                        remoteStoryDataSource.getAllProducts(name, page, pageSize, tags, tagTrees)
                    }

                    is Result.Error -> {

                        emit(
                            when (val result = remoteStoryDataSource.getAllProducts(
                                name,
                                page,
                                pageSize,
                                tags,
                                tagTrees
                            )) {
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
            } else
                emit(
                    when (val result = remoteStoryDataSource.getAllProducts(
                        name,
                        page,
                        pageSize,
                        tags,
                        tagTrees
                    )) {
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
            when (val result = remoteStoryDataSource.getAllCollectionAudioStories(
                collectionId,
                isLoggedIn = storyPreferences.isUserLoggedIn()
            )) {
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
        return cachedStoryDataSource.updateAsPausedStory(
            singleStory.entityId,
            singleStory.downloadedBytes!!
        )
    }

    fun getNextDownloadingStory(): SingleStory? {
        return cachedStoryDataSource.getNextDownloadingStory()?.toDomain()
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

    fun getNewChunk(url: String, range: String): Result<ByteArray>? {

        return remoteStoryDataSource.getNewChunk(url, range)
    }
}