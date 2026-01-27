package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.remote.CrashRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.ICrashRepository
import javax.inject.Inject

class CrashRepository @Inject constructor(
    private val crashRemoteDataSource: CrashRemoteDataSource
) : ICrashRepository {

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        return crashRemoteDataSource.reportCrash(
            title = title,
            stacktrace = stacktrace,
            appVersion = appVersion,
            androidVersion = androidVersion,
            deviceModel = deviceModel,
            deviceBrand = deviceBrand
        )
    }
}
