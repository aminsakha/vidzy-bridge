package ir.kidzyland.data.source

import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class BaseInfoDataSource @Inject constructor(
    private val baseApiService: BaseApiService
) {


    /**
     * get about us content
     */
    suspend fun getAboutUsContent(): Result<String> {
        return when (val response = baseApiService.getAboutContent()) {
            is NetworkResponse.Success -> {
                return response.body.result?.let {
                    Result.Success(it[0].content)
                } ?: run { Result.Error(Error.Empty) }
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    /**
     * get privacy policy content
     */
    suspend fun getPrivacyPolicyContent(): Result<String> {
        return when (val response = baseApiService.getPrivacyContent()) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    Result.Success(it[0].content)
                }?:run {
                    Result.Error(Error.EmptyResult)
                }
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

}