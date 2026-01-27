package ir.kidzyland.domain.usecases.crash

import ir.kidzyland.domain.repositories.ICrashRepository
import javax.inject.Inject

class ReportCrashUseCase @Inject constructor(private val iCrashRepository: ICrashRepository) {

    suspend operator fun invoke(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ) = iCrashRepository.reportCrash(
        title,
        stacktrace,
        appVersion,
        androidVersion,
        deviceModel,
        deviceBrand
    )
}
