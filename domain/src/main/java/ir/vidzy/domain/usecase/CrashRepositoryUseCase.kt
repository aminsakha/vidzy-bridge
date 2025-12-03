package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.ICrashRepository
import javax.inject.Inject

class CrashRepositoryUseCase @Inject constructor(private val crashRepository: ICrashRepository) {

    suspend operator fun invoke(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?
    ) = crashRepository.reportCrash(
        title,
        stacktrace,
        appVersion,
        androidVersion,
        deviceModel,
        deviceBrand
    )
}
