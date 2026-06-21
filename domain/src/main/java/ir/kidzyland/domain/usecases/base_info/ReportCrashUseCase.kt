package ir.kidzyland.domain.usecases.base_info

import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Inject

class ReportCrashUseCase @Inject constructor(private val baseInfoRepository: IBaseInfoRepository) {

    suspend operator fun invoke(
        title: String,
        stacktrace: String,
        appVersion: String,
        androidVersion: Int?,
        deviceModel: String?,
        deviceBrand: String?,
    ) =
        baseInfoRepository.reportCrash(
            title,
            stacktrace,
            appVersion,
            androidVersion,
            deviceModel,
            deviceBrand,
        )
}
