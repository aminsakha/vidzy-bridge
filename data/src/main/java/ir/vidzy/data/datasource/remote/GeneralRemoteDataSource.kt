package ir.vidzy.data.datasource.remote

import ir.kidzy.logger.Logger
import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.datasource.BaseDataSource
import ir.vidzy.data.extension.*
import ir.vidzy.data.model.body.CrashReportBodyDto
import ir.vidzy.data.model.response.BannerItemDto
import ir.vidzy.data.model.response.GeneralSettingResponseDto
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapFirstOrError
import ir.vidzy.data.extension.mapLastOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.model.body.CrashReportBody
import ir.vidzy.data.model.response.GeneralSettingDto
import ir.vidzy.data.model.response.toDomain
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeneralRemoteDataSource @Inject constructor(
    private val generalApiService: GeneralApiService,
    private val updateApiService: UpdateApiService
) : BaseDataSource() {

    suspend fun getBanners(): Result<List<BannerItemDto>> =
        generalApiService.getBanners()
            .mapEntitiesOrError(
                getList = { response ->
                    response.result ?: response.singleResult?.let { listOf(it) }
                },
                mapItem = { it }
            )

    suspend fun getAboutUsText(): Result<String> =
        generalApiService.getAboutUs()
            .mapLastOrError(
                getList = { it.result },
                mapOne = { it.description.toString() }
            )

    suspend fun getPrivacyText(): Result<String> =
        generalApiService.getPrivacyPolicy()
            .mapLastOrError(
                getList = { it.result },
                mapOne = { it.description.toString() }
            )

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
    ): Result<Unit> =
        generalApiService.reportCrash(
            CrashReportBody(
                title = title,
                body = stacktrace,
                appVersion = appVersion,
                androidVersion = androidVersion,
                deviceModel = deviceModel,
                deviceBrand = deviceBrand
            )
        ).mapSuccessOrError()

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

    /** rate */
    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> =
        generalApiService.isUserAllowedToRate(marketType)
            .mapEntityOrError(
                getOne = { it.singleResult ?: false },
                mapOne = { it }
            )

    /** Get last app version data from server and check to see is there an update exist or not? */
    suspend fun checkForUpdate(flavor: String): Result<GeneralSettingDto> {
        return updateApiService.checkForUpdate(flavor)
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { it }
            )
    }
}
