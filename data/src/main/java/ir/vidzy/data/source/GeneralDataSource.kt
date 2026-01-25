package ir.vidzy.data.source

import ir.kidzy.logger.Logger
import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.body.CrashReportBodyDto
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

    /**
     * Send Crash data to the server
     */
    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        return when (generalApiService.reportCrash(
            CrashReportBodyDto(
                title = title,
                body = stacktrace,
                appVersion = appVersion,
                androidVersion = androidVersion,
                deviceModel = deviceModel,
                deviceBrand = deviceBrand
            )
        )) {
            is NetworkResponse.Success -> {
                Result.Success(Unit)
            }

            else -> {
                Result.Error(Error.Unknown)
            }
        }
    }


    /**
     * get user ip
     */
    suspend fun getUserPublicIpAddress(): Result<String> {

        try {
            val ip = generalApiService.getPublicIpAddress()
            Logger.d("getUserPublicIpAddress", "user ip is  $ip")
            return Result.Success(ip)
        } catch (e: Exception) {
            Logger.d("getUserPublicIpAddress", "Exception  is  ${e.message}")
            return Result.Error(Error.NotFound)
        }

    }

    suspend fun isUsingIranianIp(): Result<Boolean> {
        try {
            val ip = generalApiService.getPublicIpAddress()
            Logger.d("getUserPublicIpAddress", "user ip is  $ip")
            val countryCode =
                generalApiService.isUsingIranianIp(baseUrl = "https://api.ipbase.com/v1/json/$ip").country_code
            Logger.d("getUserPublicIpAddress", "countryCode is  $countryCode")
            return Result.Success(countryCode == "IR")
        } catch (e: Exception) {
            Logger.d("getUserPublicIpAddress", "Exception  is  ${e.message}")
            return Result.Error(Error.NotFound)
        }
    }

    fun getSupportNumber(): String {
        return vidzyPreferences.supportNumber?.let {
            it
        } ?: kotlin.run {
            ""
        }
    }
}