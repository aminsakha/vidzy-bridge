package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.ICrashRepository
import javax.inject.Inject

class CrashRepositoryUseCase @Inject constructor(private val iCrashRepository: ICrashRepository) {

    suspend fun reportCrash(title: String,
                            stacktrace: String,
                            appVersion: String?,
                            androidVersion: String?,
                            deviceModel: String?,
                            deviceBrand: String?) = iCrashRepository.reportCrash(title, stacktrace, appVersion, androidVersion, deviceModel, deviceBrand)

}