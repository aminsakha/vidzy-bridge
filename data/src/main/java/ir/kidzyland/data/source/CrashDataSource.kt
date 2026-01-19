package ir.kidzyland.data.source

import ir.kidzyland.data.api.CrashApiService
import ir.kidzyland.data.models.body.CrashReportBody
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.mapSuccessOrError
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class CrashDataSource @Inject constructor(
    override val storyPreferences: StoryPreferences,
    private val crashApiService: CrashApiService,
) : BaseDataSource {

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
        val crashReportBody = CrashReportBody(
            title = title,
            body = stacktrace,
            appVersion = appVersion,
            androidVersion = androidVersion,
            deviceModel = deviceModel,
            deviceBrand = deviceBrand
        )
        return crashApiService.reportCrash(crashReportBody).mapSuccessOrError {
            // Ignore
        }
    }

}