package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting

interface ISettingRepository {

    suspend fun getUserSetting(): Result<UserSetting>

    fun isSetPassword(): Boolean

    suspend fun forgetSettingPassword(): Result<Unit>

    fun checkSettingPassword(password: String): Boolean

    suspend fun saveSettingChanges(userSetting: UserSetting): Result<UserSetting>

    fun getSettingPassword(): String

    fun getUsedUsageTime(): Long

    fun getWholeUsageTime(): Long

    fun isPermittedToUseApp(): Boolean

    fun calculateUsedUsageTime(usageTime: Long)

    suspend fun checkFirstTimeGettingPatentSetting()

}