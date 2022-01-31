package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class StoryRepositoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend fun getAllAudioStories(page: Int,pageSize : Int = 9, query: String?, tags: List<String>?) =
        iStoryRepository.getAllAudioStories(page,pageSize, query, tags)

    //suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun getSingleStory(storyId: Int) = iStoryRepository.getSingleStory(storyId)

    suspend fun favStory(storyId: Int) = iStoryRepository.favStory(storyId)

    suspend fun getMyFavoriteStories() = iStoryRepository.getMyFavoriteStories()


    //suspend fun downloadStoryFile(storyId: Int): Result<StoryAudioFile>

}