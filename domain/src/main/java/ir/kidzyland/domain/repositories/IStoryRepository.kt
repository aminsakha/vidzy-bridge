package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.StreamItem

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


}