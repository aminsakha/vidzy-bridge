package ir.vidzy.data.source

import ir.vidzy.data.api.BaseApiService
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject

class BaseDataSource @Inject constructor(private val baseApiService: BaseApiService) {

    suspend fun getAboutUsText() : Result<String> {
        return when(val response = baseApiService.getAboutUs()) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.last().description.toString())
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    suspend fun getPrivacyText() : Result<String> {
        return when(val response = baseApiService.getPrivacyPolicy()) {
            is NetworkResponse.Success -> {
                response.body.result?.let {
                    return Result.Success(it.last().description.toString())
                }
                Result.Error(Error.Unknown)
            }
            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }
            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }
}