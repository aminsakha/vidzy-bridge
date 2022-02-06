package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.CrashDataSource
import ir.kidzyland.domain.repositories.ICrashRepository
import ir.kidzyland.domain.base.Result

import javax.inject.Inject

class CrashRepository @Inject constructor(private val crashDataSource: CrashDataSource) :
    ICrashRepository {

    override suspend fun reportCrash(
        title: String,
        stacktrace: String,
        appVersion: String?,
        androidVersion: String?,
        deviceModel: String?,
        deviceBrand: String?
    ): Result<Unit> {
        return crashDataSource.reportCrash(
            title,
            stacktrace,
            appVersion,
            androidVersion,
            deviceModel,
            deviceBrand
        )
    }
}