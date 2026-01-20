package ir.vidzy.data.repository

import ir.vidzy.data.source.SettingDataSource
import ir.vidzy.domain.repository.ISettingRepository
import javax.inject.Inject

class SettingRepository @Inject constructor(
    private val settingDataSource: SettingDataSource
) : ISettingRepository {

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

}