package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting
import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class SettingRepositoryUseCase @Inject constructor(
    private val iSettingRepository: ISettingRepository
) {
    fun getUsedUsageTime(): Long = iSettingRepository.getUsedUsageTime()

    fun getWholeUsageTime(): Long = iSettingRepository.getWholeUsageTime()

    fun isPermittedToUseApp(): Boolean = iSettingRepository.isPermittedToUseApp()

    fun calculateUsedUsageTime(usageTime: Long) = iSettingRepository.calculateUsedUsageTime(usageTime)

    suspend fun checkFirstTimeGettingPatentSetting() = iSettingRepository.checkFirstTimeGettingPatentSetting()
}