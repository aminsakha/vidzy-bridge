package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result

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