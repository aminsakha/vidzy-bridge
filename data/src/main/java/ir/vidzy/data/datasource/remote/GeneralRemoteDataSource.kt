package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.api.RemoteConfigApiService
import ir.vidzy.data.datasource.BaseDataSource
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapLastOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.model.body.CrashReportBody
import ir.vidzy.data.model.response.BannerItemDto
import ir.vidzy.data.model.response.RemoteConfigDto
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeneralRemoteDataSource
@Inject
constructor(
    private val generalApiService: GeneralApiService,
    private val remoteConfigApiService: RemoteConfigApiService,
) : BaseDataSource() {

    suspend fun getBanners(): Result<List<BannerItemDto>> =
        generalApiService
            .getBanners()
            .mapEntitiesOrError(
                getList = { response ->
                    response.result ?: response.singleResult?.let { listOf(it) }
                },
                mapItem = { it },
            )

    suspend fun getAboutUsText(): Result<String> =
        generalApiService
            .getAboutUs()
            .mapLastOrError(getList = { it.result }, mapOne = { it.description.toString() })

    suspend fun getPrivacyText(): Result<String> =
        generalApiService
            .getPrivacyPolicy()
            .mapLastOrError(getList = { it.result }, mapOne = { it.description.toString() })

    /** Send Crash data to the server */
    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ): Result<Unit> =
        generalApiService
            .reportCrash(
                CrashReportBody(
                    title = title,
                    body = stacktrace,
                    appVersion = appVersion,
                    androidVersion = androidVersion,
                    deviceModel = deviceModel,
                    deviceBrand = deviceBrand,
                )
            )
            .mapSuccessOrError()

    suspend fun isUsingIranianIp(): Result<Boolean> {
        try {
            val ip = generalApiService.getPublicIpAddress()
            val countryCode =
                generalApiService
                    .isUsingIranianIp(baseUrl = "https://api.ipbase.com/v1/json/$ip")
                    .country_code
            return Result.Success(countryCode == "IR")
        } catch (e: Exception) {
            return Result.Error(Error.NotFound)
        }
    }

    /** rate */
    suspend fun isUserAllowedToRate(marketType: String): Result<Boolean> =
        generalApiService
            .isUserAllowedToRate(marketType)
            .mapEntityOrError(getOne = { it.singleResult ?: false }, mapOne = { it })

    /** Fetch remote config data from server. */
    suspend fun getRemoteConfig(flavor: String): Result<RemoteConfigDto> {
        return remoteConfigApiService
            .getRemoteConfig(flavor)
            .mapEntityOrError(
                getOne = { it.singleResult ?: it.result?.firstOrNull() },
                mapOne = { it },
            )
    }
}
