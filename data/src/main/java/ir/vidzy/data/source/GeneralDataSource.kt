package ir.vidzy.data.source

import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import javax.inject.Inject

class GeneralDataSource @Inject constructor(
    private val vidzyPreferences: VidzyPreferences,
    private val generalApiService: GeneralApiService
) {

    suspend fun getAboutUsText(): Result<String> {
        return when (val response = generalApiService.getAboutUs()) {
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


    suspend fun getPrivacyText(): Result<String> {
        return when (val response = generalApiService.getPrivacyPolicy()) {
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

    suspend fun getPromotion(): Result<Banner> {
        return when (val response = generalApiService.getPromotionBanner()) {
            is NetworkResponse.Success -> {
                response.body.result.let {
                    if (!it.isNullOrEmpty())
                        it[0].toDomain()?.let { promotion ->
                            return Result.Success(promotion)
                        }
                }
                return Result.Error(Error.CheckedOnce)
            }

            is NetworkResponse.ApiError -> {
                Result.Error(Error.ServerError(response.body?.getErrorMessage()))
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }

    fun seenPromotion(id: String) {
        vidzyPreferences.lastSeenPromotion = id
    }

    fun setMusicState(isMute: Boolean) {
        vidzyPreferences.backgroundMusicState = isMute
    }

    fun readMusicState(): Boolean {
        return vidzyPreferences.backgroundMusicState
    }
}