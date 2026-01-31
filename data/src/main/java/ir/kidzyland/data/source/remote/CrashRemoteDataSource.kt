package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.CrashApiService
import ir.kidzyland.data.models.response.crash.body.CrashReportBodyDTO
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class CrashRemoteDataSource @Inject constructor(
    private val crashApiService: CrashApiService,
) {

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
        val crashReportBodyDTO = CrashReportBodyDTO(
            title = title,
            body = stacktrace,
            appVersion = appVersion,
            androidVersion = androidVersion,
            deviceModel = deviceModel,
            deviceBrand = deviceBrand
        )
        return crashApiService.reportCrash(crashReportBodyDTO)
            .mapSuccessOrError()
    }
}
