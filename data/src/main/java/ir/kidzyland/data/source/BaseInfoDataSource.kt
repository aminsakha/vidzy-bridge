package ir.kidzyland.data.source

import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class BaseInfoDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val baseApiService: BaseApiService,
) : BaseDataSource {


    /**
     * get about us content
     */
    suspend fun getAboutUsContent(): Result<String> {
        return baseApiService.getAboutContent()
            .mapFirstOrError(
                getList = {
                    it.result
                },
                mapOne = {
                    it.content
                },
                emptyError = Error.Empty
            )
    }

    /**
     * get privacy policy content
     */
    suspend fun getPrivacyPolicyContent(): Result<String> {
        return baseApiService.getPrivacyContent()
            .mapFirstOrError(
                getList = {
                    it.result
                },
                mapOne = {
                    it.content
                },
                emptyError = Error.EmptyResult
            )
    }

}