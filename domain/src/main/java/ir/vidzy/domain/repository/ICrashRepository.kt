package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result

interface ICrashRepository {

    suspend fun reportCrash(
                            title: String,
                            stacktrace: String,
                            appVersion: String?,
                            androidVersion: String?,
                            deviceModel: String?,
                            deviceBrand: String?
        ): Result<Unit>
}