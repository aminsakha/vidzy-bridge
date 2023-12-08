package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting
import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class SettingRepositoryUseCase @Inject constructor(
    private val iSettingRepository: ISettingRepository
) {

    suspend fun getUserSetting() = iSettingRepository.getUserSetting()

    fun isSetPassword() = iSettingRepository.isSetPassword()

    fun getSettingPassword() = iSettingRepository.getSettingPassword()

    suspend fun forgetSettingPassword(): Result<Unit> = iSettingRepository.forgetSettingPassword()

    fun checkSettingPassword(password: String): Boolean =
        iSettingRepository.checkSettingPassword(password)

    suspend fun saveSettingChanges(userSetting: UserSetting): Result<UserSetting> =
        iSettingRepository.saveSettingChanges(userSetting)

    fun getUsedUsageTime(): Long = iSettingRepository.getUsedUsageTime()

    fun getWholeUsageTime(): Long = iSettingRepository.getWholeUsageTime()

    fun isPermittedToUseApp(): Boolean = iSettingRepository.isPermittedToUseApp()

    fun calculateUsedUsageTime(usageTime: Long) = iSettingRepository.calculateUsedUsageTime(usageTime)

    suspend fun checkFirstTimeGettingPatentSetting() = iSettingRepository.checkFirstTimeGettingPatentSetting()
}