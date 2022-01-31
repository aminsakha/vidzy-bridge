package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.response.StoryListResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Story
import javax.inject.Inject

class RemoteStoryDataSource @Inject constructor(private val storyApiService: StoryApiService) {


    /**
     * Get stories list page by page
     * @param page page number
     */

    suspend fun getStories(
        isLoggedIn: Boolean,
        page: Int,
        pageSize : Int,
        query: String?,
        tags: List<String>?
    ): Result<List<Story>> {
        return when (val response =
            getStoriesResponseByAuthStatus(isLoggedIn, page, query = query, tags = tags)) {
            is NetworkResponse.Success -> {
                val stories = response.body.entities
                stories?.let { items ->
                    return Result.Success(items.map { it.toDomain() })
                } ?: kotlin.run {
                    return Result.Error(Error.NotFound)
                }
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
            }
            is NetworkResponse.AuthenticationError -> {
                Result.Error(Error.TokenExpired)
            }
            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Network)
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    private suspend fun getStoriesResponseByAuthStatus(
        isLoggedIn: Boolean,
        page: Int,
        query: String?,
        tags: List<String>?
    ): GenericResponse<StoryListResponse> {
        return if (isLoggedIn)
            storyApiService.getAllAudioStories(page = page, query = query, tags = tags)
        else
            storyApiService.getAllAudioStoriesForGuest(page = page, query = query, tags = tags)
    }


}