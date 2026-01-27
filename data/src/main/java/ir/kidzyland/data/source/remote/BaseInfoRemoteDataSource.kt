package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class BaseInfoRemoteDataSource @Inject constructor(
    private val baseApiService: BaseApiService,
) {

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
