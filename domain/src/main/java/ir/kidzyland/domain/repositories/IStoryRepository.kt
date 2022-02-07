package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.models.Story
import ir.kidzyland.domain.base.Result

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
    ): Result<List<Story>>

    //suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun getSingleStory(storyId: Int): Result<Story>

    suspend fun favStory(storyId: Int): Result<Unit>

    suspend fun getMyFavoriteStories(): Result<List<Story>>

    //suspend fun downloadStoryFile(storyId: Int): Result<StoryAudioFile>


}