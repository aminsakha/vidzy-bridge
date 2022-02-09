package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {


    /**
     * Token
     */
    fun getToken(): String? = iStoryRepository.getToken()

    suspend fun refreshToken() = iStoryRepository.refreshToken()


    suspend fun getAllAudioStories(page: Int, pageSize: Int, query: String?, tags: List<String>?) =
        iStoryRepository.getAllAudioStories(page, pageSize, query, tags)

    //suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun getSingleStory(entityId: Long) = iStoryRepository.getSingleStory(entityId)

    suspend fun favStory(storyId: Int) = iStoryRepository.favStory(storyId)

    suspend fun getMyFavoriteStories() = iStoryRepository.getMyFavoriteStories()


    //suspend fun downloadStoryFile(storyId: Int): Result<StoryAudioFile>

}