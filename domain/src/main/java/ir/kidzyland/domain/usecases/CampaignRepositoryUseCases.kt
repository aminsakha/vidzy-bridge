package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.repositories.ICampaignRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CampaignRepositoryUseCases @Inject constructor(private val iCampaignRepository: ICampaignRepository) {

    suspend fun getGuid() = iCampaignRepository.getGuid()

    suspend fun getUserStoryStatics(tagTreeId: String?) =
        iCampaignRepository.getUserStoryStatics(tagTreeId)

    fun getAllCampaignStories(
        page: Int,
        pageSize: Int,
        tagTree: String,
    ): Flow<Result<List<SingleStory>>> =
        iCampaignRepository.getAllCampaignStories(page, pageSize, tagTree)


    fun isUserLogin(): Boolean = iCampaignRepository.isUserLogin()


}