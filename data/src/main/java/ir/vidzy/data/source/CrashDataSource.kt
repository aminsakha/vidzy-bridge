package ir.vidzy.data.source

import ir.vidzy.data.api.CrashApiService
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.model.body.CrashReportBody
import ir.vidzy.data.model.response.adapter.NetworkResponse
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject

class CrashDataSource @Inject constructor(
    private val crashApiService: CrashApiService,
) {

    /**
     * Send Crash data to the server
     */
    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: String?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        return when (crashApiService.reportCrash(
            CrashReportBody(
                title = title,
                body = stacktrace,
                appVersion = appVersion,
                _androidVersion = androidVersion,
                _deviceModel = deviceModel,
                _deviceBrand = deviceBrand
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

}