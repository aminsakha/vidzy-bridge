package ir.kidzyland.data.source

import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.models.Collection
import ir.kidzyland.domain.models.HomeTagTree
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StoryRateReport
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class StoryDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val remoteStoryDataSource: RemoteStoryDataSource,
    private val cachedStoryDataSource: CachedStoryDataSource) {


    private fun getGuestPlayRemainCount(): Int {
        return storyPreferences.getGustPlayRemainCount()
    }

    /**
     * Get Stories list page by page
     * @param page page number
     */
    fun getAllStories(
        pageSize: Int,
        query: String?,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            emit(
                when (
                    val result = remoteStoryDataSource.getAllStories(
                        storyPreferences.isUserLoggedIn(),
                        pageSize = pageSize,
                        query = query,
                    )
                ) {
                    is Result.Success -> {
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
        pageSize: Int,
        name: String,
    ): Result<List<SingleStory>> {
        return when (val result = remoteStoryDataSource.searchForStory(page, pageSize, name)) {
            is Result.Success -> {
//                updateItemsDownloadState(result.data)
                result
            }

            is Result.Error -> result
        }
    }

    suspend fun getStory(entityId: Long): Result<SingleStory> {
        return when (
            val result = remoteStoryDataSource.getStory(
                entityId
            )
        ) {
            is Result.Success -> {
                result
            }

            is Result.Error -> result
        }
    }

    suspend fun registerStoryHLS(entityId: Long) =
        remoteStoryDataSource.registerStoryHLS(entityId)

    suspend fun getSuggestedStories(
        storyId: Long,
    ): Result<List<SingleStory>> =
        remoteStoryDataSource.getSuggestedStories(storyId)

    suspend fun getSuggestedStoriesForSearch(): Result<List<SingleStory>> =
        remoteStoryDataSource.getSuggestedStoriesForSearch()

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

    suspend fun getAllStoryDynamicTagTree(): Result<List<HomeTagTree>> =
        remoteStoryDataSource.getAllStoryDynamicTagTree()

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
        tagTrees: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            emit(
                when (
                    val result = remoteStoryDataSource.getAllProducts(
                        name,
                        page,
                        pageSize,
                        tagTrees
                    )
                ) {
                    is Result.Success -> {
                        result
                    }

                    else ->
                        result
                }
            )
        }
    }

    suspend fun getAllBanners(type: BannerType): Result<List<Banner>> {
        return remoteStoryDataSource.getAllBanners(type)
    }

    fun getQueryStories(code: String, category: String): Flow<Result<List<SingleStory>>> {
        return flow {

            when (val result = remoteStoryDataSource.getQueryStories(code, category)) {
                is Result.Success -> {
                    emit(result)
                }

                is Result.Error -> {
                    emit(result)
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
                    emit(result)
                }

                is Result.Error -> {
                    emit(result)
                }
            }
        }
    }

    fun getAllProductsOfCategory(
        categoryName: String,
        page: Int,
        pageSize: Int,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            when (
                val result = remoteStoryDataSource.getAllProductsOfCategory(
                    categoryName,
                    page, pageSize
                )
            ) {
                is Result.Success -> {
                    emit(result)
                }

                is Result.Error -> {
                    emit(result)
                }
            }
        }
    }

    fun updateUserChangedSliderTimerCount(timerCount: Int?) {
        if (timerCount != null) {
            storyPreferences.userChangedSliderWaitingTimerCount = timerCount
        }
    }

    fun getUserChangedSliderTimerCount(): Int {
        return storyPreferences.userChangedSliderWaitingTimerCount
    }


    suspend fun rateStory(postId: Int, rate: Int): Result<Boolean> {
        return remoteStoryDataSource.rateStory(postId, rate)
    }

    suspend fun getRatingReportByStoryId(storyId: Long): Result<StoryRateReport> {
        return remoteStoryDataSource.getRatingReportByStoryId(storyId)
    }

}
