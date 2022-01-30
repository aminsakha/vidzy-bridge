package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.models.Story
import ir.kidzyland.domain.base.Result

interface IStoryRepository {


    suspend fun getAllAudioStories(page : Int, query : String, tags : List<String>): Result<List<Story>>

    //suspend fun getAllInteractiveStories(): Result<List<>>

    suspend fun getSingleStory(storyId: Int): Result<Story>

    suspend fun favStory(storyId: Int): Result<Unit>

    //suspend fun downloadStoryFile(storyId: Int): Result<StoryAudioFile>





}