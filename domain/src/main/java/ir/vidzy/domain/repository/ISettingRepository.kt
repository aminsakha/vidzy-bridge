package ir.vidzy.domain.repository

interface ISettingRepository {

    fun getUsedUsageTime(): Long

    fun getWholeUsageTime(): Long

    fun isPermittedToUseApp(): Boolean

    fun calculateUsedUsageTime(usageTime: Long)

}