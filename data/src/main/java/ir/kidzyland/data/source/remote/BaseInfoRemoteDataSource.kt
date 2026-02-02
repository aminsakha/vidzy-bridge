package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.models.response.banner.toDomain
import ir.kidzyland.data.models.response.crash.body.CrashReportBody
import ir.kidzyland.data.models.response.update.toDomain
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.Update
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

    suspend fun getAllBanners(): Result<List<Banner>> {
        return baseApiService.getAllBanners().mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain() },
        )
    }


    suspend fun checkForUpdate(currentVersionCode: Int): Result<Update> {
        return baseApiService.checkForUpdate()
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { item -> item.toDomain(currentVersionCode) },
                emptyError = Error.Unknown,
            )
    }

    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        val crashReportBody = CrashReportBody(
            title = title,
            body = stacktrace,
            appVersion = appVersion,
            androidVersion = androidVersion,
            deviceModel = deviceModel,
            deviceBrand = deviceBrand
        )
        return baseApiService.reportCrash(crashReportBody)
            .mapSuccessOrError()
    }
}
