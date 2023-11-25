package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.ICrashRepository
import javax.inject.Inject

class CrashRepositoryUseCase @Inject constructor(private val iCrashRepository: ICrashRepository) {

    suspend fun reportCrash(title: String,
                            stacktrace: String,
                            appVersion: String,
                            androidVersion: Int?,
                            deviceModel: String?,
                            deviceBrand: String?) = iCrashRepository.reportCrash(title, stacktrace, appVersion, androidVersion, deviceModel, deviceBrand)

}