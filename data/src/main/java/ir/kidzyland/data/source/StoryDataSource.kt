package ir.kidzyland.data.source

import ir.kidzy.logger.Logger
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.DownloadLicense
import ir.kidzyland.domain.models.DownloadResponse
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StreamItem
import ir.kidzyland.domain.models.TagTree
import ir.kidzyland.domain.models.toInt
import ir.kidzyland.domain.util.DownloadListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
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

    fun updateDownloadingStoryEntity(singleStory: SingleStory): Boolean {
        return cachedStoryDataSource.updateDownloadStoryEntity(singleStory)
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

    suspend fun getNewChunk(url: String, range: String): Result<ByteArray> {
        return remoteStoryDataSource.getNewChunk(url, range)
    }

    fun downloadStoryFile(
        file: File,
        story: SingleStory,
        downloadRange: Int,
        tryAgainCountLimit: Int,
        downloadListener: DownloadListener
    ) {
        CoroutineScope(Dispatchers.IO).launch {

            val resultArrays = try {
                file.readBytes()
            } catch (e: java.lang.Exception) {
                byteArrayOf()
            }

            val offset = resultArrays.size
            var range = downloadRange

            if (story.size!!.minus(resultArrays.size) <= downloadRange) {
                range = story.size!!.minus(resultArrays.size).toInt()
            }
            updateAsIsDownloadingStory(story)
            getChunks(
                story,
                offset,
                range,
                resultArrays,
                file,
                tryAgainCountLimit,
                downloadListener
            )
        }
    }

    private suspend fun getChunks(
        story: SingleStory,
        offset: Int,
        range: Int,
        resultArray: ByteArray,
        file: File,
        tryAgainCountLimit: Int,
        downloadListener: DownloadListener,
        downloadRetryCounter: Int = 0
    ) {
        var downloadRetryCounter = downloadRetryCounter
        val storySize = story.size!!
        when (val result = remoteStoryDataSource.getNewChunk(
            story.downloadLink!!,
            "$offset-$range"
        )) {
            is Result.Success -> {
                val lastResultArrays = resultArray.plus(result.data)

                Logger.d("DOWNLOAD", "resultArrays size  is : ${lastResultArrays.size}")

                downloadListener.onProgress(
                    story,
                    (lastResultArrays.size.toFloat().div(storySize) * 100).toInt()
                )

                story.downloadedBytes = lastResultArrays.size.toLong()

                val newOffset = offset + range
                if (newOffset >= storySize) {
                    Logger.d(
                        "DOWNLOAD",
                        "offset is bigger than downloadStorySize and download is finished !"
                    )
                    saveFile(
                        story,
                        lastResultArrays,
                        file,
                        DownloadState.DOWNLOAD_COMPLETED,
                        downloadListener
                    )
                } else if (newOffset + range >= storySize) {
                    val newRange = storySize.toInt() - newOffset
                    Logger.d("DOWNLOAD", "new range is : $newRange")
                    getChunks(
                        story,
                        newOffset,
                        newRange,
                        lastResultArrays,
                        file,
                        tryAgainCountLimit,
                        downloadListener
                    )
                } else {
                    getChunks(
                        story,
                        newOffset,
                        range,
                        lastResultArrays,
                        file,
                        tryAgainCountLimit,
                        downloadListener
                    )
                }
            }

            else -> {
                Logger.d("DOWNLOAD", "DownLOAD FAILED ")
                delay(2000)
                Logger.d("DOWNLOAD", "TWO SECOND DELAY ")

                downloadRetryCounter += 1
                Logger.d("DOWNLOAD", "DownLOAD Counter = $downloadRetryCounter ")

                if (downloadRetryCounter <= tryAgainCountLimit) getChunks(
                    story,
                    offset,
                    range,
                    resultArray,
                    file,
                    tryAgainCountLimit,
                    downloadListener,
                    downloadRetryCounter
                )
                else {
                    downloadListener.onError(21, "DownLOAD FAILED")
                }
            }
        }
    }

    private fun saveFile(
        downloadingStory: SingleStory,
        resultArrays: ByteArray,
        file: File,
        downloadState: DownloadState,
        downloadListener: DownloadListener
    ) {
        try {
            if (!file.exists()) {
                file.createNewFile()
                Logger.d("DOWNLOAD", "file write is created ! ")
            }
            val fos = FileOutputStream(file)
            fos.write(resultArrays)
            Logger.d("DOWNLOAD", "file write is written  ! ")
            fos.close()
            CoroutineScope(Dispatchers.IO).launch {

                val resul = when (downloadState) {
                    DownloadState.DOWNLOAD_COMPLETED -> {
                        downloadingStory.downloadState = downloadState
                        updateDownloadStoryAsDownloaded(
                            downloadingStory
                        )
                    }

                    DownloadState.IS_PAUSED -> {
                        updateAsPausedStory(downloadingStory)
                    }

                    DownloadState.HAS_ERROR -> {
                        updateAsPausedStory(downloadingStory)
                    }

                    else -> {
                        true
                    }
                }

                if (resul) {
                    downloadListener.onDownloadCompleted(downloadingStory)
                } else
                    downloadListener.onError(22, "Could not update model as downloaded !")
            }

        } catch (e: Exception) {
            Logger.d("DOWNLOAD", "file write Exception is :  ${e.message}")
            downloadListener.onError(23, "file write Exception !")
        }
    }

    suspend fun downloadStoryFile(
        file: File,
        story: SingleStory,
        downloadRange: Int,
        tryAgainCountLimit: Int
    ): Flow<Result<DownloadResponse>> {
        Logger.d("DOWNLOAD", "Before flow Start")
        return flow {
            Logger.d("DOWNLOAD", "flow Start")

            var resultArrays = try {
                file.readBytes()
            } catch (e: java.lang.Exception) {
                byteArrayOf()
            }

            var offset = resultArrays.size
            var range = downloadRange
            val storySize = story.size!!.toInt()
            var downloadRetryCounter = 0

            if (storySize.minus(resultArrays.size) < downloadRange) {
                range = storySize.minus(resultArrays.size)
            }

//            updateAsIsDownloadingStory(story)

            while (offset < storySize) {
                when (val result = remoteStoryDataSource.getNewChunk(
                    story.downloadLink!!,
                    "$offset-$range"
                )) {
                    is Result.Success -> {
                        downloadRetryCounter = 0

                        val lastResultArrays = resultArrays.plus(result.data)
                        Logger.d("DOWNLOAD", "resultArrays size  is : ${lastResultArrays.size}")
                        story.downloadedBytes = lastResultArrays.size.toLong()



//                        (lastResultArrays.size.toFloat().div(storySize) * 100).toInt()

                        offset += range
                        if (offset >= storySize) {
                            Logger.d(
                                "DOWNLOAD",
                                "offset is bigger than downloadStorySize and download is finished !"
                            )
                            story.downloadState = DownloadState.DOWNLOAD_COMPLETED
                            updateDownloadingStoryEntity(story)



//                            saveFile(
//                                story,
//                                lastResultArrays,
//                                file,
//                                DownloadState.DOWNLOAD_COMPLETED
//                            )

                        } else {
                            story.downloadState = DownloadState.IS_DOWNLOADING
                            updateDownloadingStoryEntity(story)
//                            saveFile(
//                                story,
//                                lastResultArrays,
//                                file,
//                                DownloadState.IS_DOWNLOADING
//                            )
                        }

                        emit(
                            Result.Success(
                                DownloadResponse(
                                    story,
                                    result.data
                                )
                            )
                        )
                    }

                    else -> {
                        Logger.d("Bee", "DownLOAD FAILED ")
                        downloadRetryCounter += 1
                        Logger.d("Bee", "DownLOAD Counter = $downloadRetryCounter ")

                        if (downloadRetryCounter <= tryAgainCountLimit)
                            continue
                        else {
//                            deleteDownloadedStory(story)
                            emit(Result.Error(ir.kidzyland.domain.base.Error.Unknown))
                            break
                        }
                    }
                }

            }

        }
    }
}