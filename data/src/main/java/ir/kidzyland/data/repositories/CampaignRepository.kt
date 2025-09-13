package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.CampaignDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.CampaignGuid
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.models.UserStoryStatics
import ir.kidzyland.domain.repositories.ICampaignRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CampaignRepository @Inject constructor(private val campaignDataSource: CampaignDataSource) :
    ICampaignRepository {

    override suspend fun getGuid(): Result<List<CampaignGuid?>> {
        return campaignDataSource.getAllGuid()
    }

    override suspend fun getUserStoryStatics(tagTreeId: String?): Result<UserStoryStatics> {
        return campaignDataSource.getUserStoryStatics(tagTreeId)
    }

    override fun getAllCampaignStories(
        page: Int,
        pageSize: Int,
        tagTree: String,
    ): Flow<Result<List<SingleStory>>> {
        return campaignDataSource.getCampaignStories(page, pageSize, listOf(tagTree) )
    }

    override fun isUserLogin(): Boolean = campaignDataSource.isUserLogin()
}