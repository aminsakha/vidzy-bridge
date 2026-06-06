package ir.vidzy.data.datasource.local

import ir.kidzy.logger.Logger
import ir.vidzy.data.preferences.VidzyPreferences
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingLocalDataSource @Inject constructor(private val vidzyPreferences: VidzyPreferences) {

    private fun usageTimerIsActive(): Boolean = /*vidzyPreferences.usageTimerIsActive*/ false

    fun getUsedUsageTime(): Long = vidzyPreferences.usedUsageTime

    fun getWholeUsageTime(): Long = vidzyPreferences.wholeUsageTime

    fun calculateUsedUsageTime(usageTime: Long) {
        if (usageTimerIsActive() && isPermittedToUseApp()) {
            val usedTime = vidzyPreferences.usedUsageTime
            vidzyPreferences.usedUsageTime = usedTime + usageTime
            Logger.d("timerLog", "lastSaveUsageTimeDate is :  saved !! ")
            vidzyPreferences.lastSaveUsageTimeDate = System.currentTimeMillis() / 1000
        }
    }

    private fun getLastSaveUsageTimeDate() = vidzyPreferences.lastSaveUsageTimeDate

    fun isPermittedToUseApp(): Boolean {
        val lastSavedTime = getLastSaveUsageTimeDate()
        val currentTime = System.currentTimeMillis() / 1000
        val days = TimeUnit.DAYS.convert(currentTime - lastSavedTime, TimeUnit.SECONDS)
        Logger.d("timerLog", "currentTime is :  $currentTime" + "lastSavedTime is : $lastSavedTime")
        Logger.d("timerLog", "days is :  $days")
        if (days > 0) {
            vidzyPreferences.usedUsageTime = 0
        }
        return !usageTimerIsActive() ||
            (usageTimerIsActive() && getWholeUsageTime() - getUsedUsageTime() > 0)
    }
}
