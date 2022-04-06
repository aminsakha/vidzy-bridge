package ir.vidzy.data.repository

import ir.vidzy.data.source.CrashDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.ICrashRepository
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