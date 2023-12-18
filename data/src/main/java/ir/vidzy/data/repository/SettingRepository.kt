package ir.vidzy.data.repository

import ir.vidzy.data.source.SettingDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting
import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class SettingRepository @Inject constructor(
    private val settingDataSource: SettingDataSource
) : ISettingRepository {

    override suspend fun getUserSetting(): Result<UserSetting> {
        return settingDataSource.getUserSetting()
    }

    override fun isSetPassword(): Boolean {
        return settingDataSource.isSetPassword()
    }

    override suspend fun forgetSettingPassword(): Result<Unit> {
        return settingDataSource.forgetSettingPassword()
    }

    override fun checkSettingPassword(password: String): Boolean {
        return settingDataSource.checkSettingPassword(password)
    }

    override suspend fun saveSettingChanges(userSetting: UserSetting): Result<UserSetting> {
        return settingDataSource.saveSettingChanges(userSetting)
    }

    override fun getSettingPassword(): String {
        return settingDataSource.getSettingPassword()
    }

    override fun getUsedUsageTime(): Long {
        return settingDataSource.getUsedUsageTime()
    }

    override fun getWholeUsageTime(): Long {
        return settingDataSource.getWholeUsageTime()
    }

    override fun isPermittedToUseApp(): Boolean {
        return settingDataSource.isPermittedToUseApp()
    }

    override fun calculateUsedUsageTime(usageTime: Long) {
        return settingDataSource.calculateUsedUsageTime(usageTime)
    }

    override suspend fun checkFirstTimeGettingPatentSetting() {
        settingDataSource.checkFirstTimeGettingPatentSetting()
    }


}