package ir.kidzyland.data.source

import ir.kidzyland.data.api.CrashApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.body.CrashReportBody
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class CrashDataSource @Inject constructor(
    private val crashApiService: CrashApiService,
    private val userDAO: UserDAO,
) {

    /**
     * Send Crash data to the server
     */
    suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String?,
        androidVersion: String?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {

        val userId: Long? = userDAO.getUser()?.id

        return when (crashApiService.reportCrash(
            CrashReportBody(
                crashTitle = title,
                crashStackTrace = stacktrace,
                pODUserID = userId,
                appVersion = appVersion,
                oSVersion = androidVersion,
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

}