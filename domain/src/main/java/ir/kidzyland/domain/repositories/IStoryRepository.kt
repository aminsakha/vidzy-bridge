package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory

interface IStoryRepository {

    /**
     * Token
     */
    fun getToken(): String?

    suspend fun refreshToken(): Result<String>


    suspend fun getAllAudioStories(
        page: Int,
        pageSize: Int,
        query: String?,
        tags: List<String>?
    ): Result<List<SingleStory>>

    //suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun getSingleStory(entityId: Long): Result<SingleStory>

    suspend fun favStory(storyId: Int): Result<Unit>

    suspend fun getMyFavoriteStories(): Result<List<SingleStory>>

    //suspend fun downloadStoryFile(storyId: Int): Result<StoryAudioFile>


}