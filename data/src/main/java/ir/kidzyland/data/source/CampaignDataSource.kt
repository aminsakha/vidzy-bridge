package ir.kidzyland.data.source

import android.text.TextUtils
import ir.kidzyland.data.api.CampaignApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.CampaignGuid
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.UserStoryStatics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CampaignDataSource @Inject constructor(
    private val campaignApiService: CampaignApiService,
    private val storyApiService: StoryApiService,
    private val storyPreferences: StoryPreferences,
) {

    // TODO: will be fix in the future
    suspend fun getAllGuid(): Result<List<CampaignGuid?>> {
        return when (val response = campaignApiService.getAllGuide()) {
            is NetworkResponse.Success -> {
                Result.Error(Error.Empty)
            }
            /*                val items = response.body.result?.map {
                                it.toDomain()
                            }

                            if (items.isEmpty())
                                Result.Error(Error.Empty)
                            else
                                Result.Success(items)
                        }*/

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    // TODO: will be fix in the future
    suspend fun getUserStoryStatics(tagTreeId: String?): Result<UserStoryStatics> {
        return when (val response = storyApiService.getUserStoryStatics(tagTreeId)) {
            is NetworkResponse.Success -> {
                /*                val item = response.body.entity
                                item?.let {
                                    val userStoryStatics = item.toDomain()
                                    Result.Success(userStoryStatics)
                                } ?: run {
                                    Result.Success(UserStoryStatics(mutableListOf(), 0))
                                }*/
                Result.Error(Error.EmptyResult)
            }

            is NetworkResponse.NetworkError -> {
                Result.Error(Error.Internet)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    // TODO: will be fix in the future
    fun getCampaignStories(
        page: Int,
        pageSize: Int,
        tagTrees: List<String>?,
    ): Flow<Result<List<SingleStory>>> {
        return flow {
            emit(
                when (
                    val response = storyApiService.getAllProducts(
                        name = null,
                        page = page,
                        pageSize = pageSize,
                        tagTrees = tagTrees
                    )
                ) {
                    is NetworkResponse.Success -> {
                        /*                        val stories = response.body.entities
                                                stories.let { items ->
                                                    val mappedItems = items.map { it.toDomain() }
                                                    Result.Success(mappedItems)
                                                }*/
                        Result.Error(Error.TokenExpired)

                    }

                    is NetworkResponse.ApiError -> {
                        Result.Error(Error.ServerError(response.body.getJoinedErrorMessages()))
                    }

                    is NetworkResponse.AuthenticationError -> {
                        Result.Error(Error.TokenExpired)
                    }

                    is NetworkResponse.NetworkError -> {
                        Result.Error(Error.Internet)
                    }

                    else -> {
                        Result.Error(Error.Unknown)
                    }
                }
            )
        }
    }

    fun isUserLogin(): Boolean {
        return storyPreferences.userToken?.let {
            !TextUtils.isEmpty(storyPreferences.userToken)
        } ?: run { false }
    }
}
