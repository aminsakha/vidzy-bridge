package ir.kidzyland.data.source

import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.*
import ir.kidzyland.domain.models.Collection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource,
    private val cachedStoryDataSource: CachedStoryDataSource
) {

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
        return remoteStoryDataSource.getStories(
            storyPreferences.isUserLoggedIn(),
            page = page,
            pageSize = pageSize,
            query = query,
            tags = tags
        )
    }


    /**
     * Get home page stories first cache
     */
    suspend fun getHomePageStories(): Result<List<SingleStory>> {
        return when (val cacheResult = cachedStoryDataSource.getHomePageStories()) {
            is Result.Success -> {
                CoroutineScope(Dispatchers.IO).launch { remoteStoryDataSource.getHomePageStoriesFromServer() }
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
        return remoteStoryDataSource.searchForStory(page, name)
    }


    suspend fun getStory(entityId: Long): Result<SingleStory> =
        remoteStoryDataSource.getStory(
            storyPreferences.isUserLoggedIn(), entityId
        )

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
                    is Result.Error -> {
                        emit(
                            remoteStoryDataSource.getAllProducts(
                                name,
                                page,
                                pageSize,
                                tags,
                                tagTrees
                            )
                        )
                    }
                    else -> {
                        emit(cachedData)
                        remoteStoryDataSource.getAllProducts(name, page, pageSize, tags, tagTrees)
                    }
                }
            } else
                emit(remoteStoryDataSource.getAllProducts(name, page, pageSize, tags, tagTrees))
        }
    }

    suspend fun getAllBanners(): Result<List<Banner>> {
        return remoteStoryDataSource.getAllBanners()
    }

    fun getQueryStories(code: String, category: String): Flow<Result<List<SingleStory>>> {
        return flow {

            when (val cachedData = cachedStoryDataSource.getAllProducts(category)) {
                is Result.Success -> {
                    emit(cachedData)
                    remoteStoryDataSource.getQueryStories(code, category)
                }
                else -> emit(remoteStoryDataSource.getQueryStories(code, category))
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
            emit(
                remoteStoryDataSource.getAllCollectionAudioStories(
                    collectionId,
                    isLoggedIn = storyPreferences.isUserLoggedIn()
                )
            )
        }
    }

//    suspend fun downloadRequest(entityId: Long, storyQuality: Int): Result<DownloadStream> {
//        Log.d(
//            "DownloadHelper",
//            "entity id is :  $entityId   , token is  :  ${storyPreferences.userToken}"
//        )
//        return when (val response =
//            storyApiService.downloadRequest(entityId, storyQuality)) {
//            is NetworkResponse.Success -> {
//                response.body.singleResult?.let { item ->
//                    return storyPreferences.userToken?.let {
//                        Result.Success(item.toDomain(it))
//                    } ?: kotlin.run {
//                        Result.Error(NotLoggedIn)
//                    }
//                }
//                Result.Error(Unknown)
//            }
//            is NetworkResponse.ApiError -> {
//                when (response.code) {
//                    HttpURLConnection.HTTP_FORBIDDEN -> Result.Error(AccessDenied)
//                    HttpURLConnection.HTTP_NOT_FOUND -> Result.Error(NotFound)
//                    else -> Result.Error(ServerError(response.body.getJoinedErrorMessages()))
//                }
//            }
//            is NetworkResponse.NetworkError -> Result.Error(Internet)
//            else -> Result.Error(Unknown)
//        }
//    }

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

    suspend fun getAllDownloadedStories(): Result<List<SingleStory>> {
        return cachedStoryDataSource.getAllDownloadedStories()
    }

    fun updateStoryDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
        return cachedStoryDataSource.updateStoryDownloadedBytes(entityId, downloadedBytes)
    }

    fun isStoryExist(entityId: Long): Boolean {
        return cachedStoryDataSource.isStoryExist(entityId)
    }
}