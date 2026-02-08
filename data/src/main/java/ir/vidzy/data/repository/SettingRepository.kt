package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.SettingLocalDataSource
import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class SettingRepository @Inject constructor(
    private val settingLocalDataSource: SettingLocalDataSource
) : ISettingRepository {

    override fun getUsedUsageTime(): Long {
        return settingLocalDataSource.getUsedUsageTime()
    }

    override fun getWholeUsageTime(): Long {
        return settingLocalDataSource.getWholeUsageTime()
    }

    override fun isPermittedToUseApp(): Boolean {
        return settingLocalDataSource.isPermittedToUseApp()
    }

    override fun calculateUsedUsageTime(usageTime: Long) {
        return settingLocalDataSource.calculateUsedUsageTime(usageTime)
    }

}