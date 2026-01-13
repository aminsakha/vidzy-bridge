package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.CampaignGuid
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.UserStoryStatics
import kotlinx.coroutines.flow.Flow

interface ICampaignRepository {

    suspend fun getGuid(): Result<List<CampaignGuid?>>

    suspend fun getUserStoryStatics(tagTreeId: String?): Result<UserStoryStatics>

    fun getAllCampaignStories(
        page: Int,
        pageSize: Int,
        tagTree: String,
    ): Flow<Result<List<SingleStory>>>

    fun isUserLogin(): Boolean
}